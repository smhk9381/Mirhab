package com.example.data.repo

import com.example.data.local.AzkaarDao
import com.example.data.local.AzkaarEntity
import com.example.data.local.GardenDao
import com.example.data.local.GardenItemEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.SalahLogDao
import com.example.data.local.SalahLogEntity
import com.example.data.local.SeedCatalogs
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ZikrLogEntity
import com.example.data.model.GardenSourceType
import com.example.data.model.GardenSpecies
import com.example.data.model.HabitCategory
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.model.VerificationMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.withLock
import kotlin.math.abs

data class SalahCompletionResult(
    val prayer: PrayerType,
    val previousStreak: Int,
    val newStreak: Int,
    val streakIncremented: Boolean,
    val plantedSpeciesLabel: String?,
    val gardenTotalCount: Int
)

data class HabitWithProgress(
    val habit: HabitEntity,
    val progressCount: Int,
    val completed: Boolean
)

data class AzkaarWithProgress(
    val azkaar: AzkaarEntity,
    val currentCount: Int,
    val targetCount: Int,
    val completed: Boolean
)

class SalahRepository(
    private val salahLogDao: SalahLogDao,
    private val habitDao: HabitDao,
    private val azkaarDao: AzkaarDao,
    private val gardenDao: GardenDao,
    private val preferencesRepo: UserPreferencesRepository
) {
    val allSalahLogs: Flow<List<SalahLogEntity>> = salahLogDao.observeAllLogs()
    val allHabits: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    val enabledHabits: Flow<List<HabitEntity>> = habitDao.observeEnabledHabits()
    val allHabitLogs: Flow<List<HabitLogEntity>> = habitDao.observeAllHabitLogs()
    val allAzkaar: Flow<List<AzkaarEntity>> = azkaarDao.observeAllAzkaar()
    val allZikrLogs: Flow<List<ZikrLogEntity>> = azkaarDao.observeAllZikrLogs()
    val gardenItems: Flow<List<GardenItemEntity>> = gardenDao.observeAllGardenItems()

    private val seedMutex = kotlinx.coroutines.sync.Mutex()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (habitDao.getHabitCount() == 0) {
                habitDao.insertAllHabits(SeedCatalogs.defaultGoodDeeds)
            }
            if (azkaarDao.getAzkaarCount() == 0) {
                azkaarDao.insertAllAzkaar(SeedCatalogs.authenticAzkaarCatalog)
            }
        }
    }

    fun observeHabitsForDay(epochDay: Long): Flow<List<HabitWithProgress>> {
        return combine(
            habitDao.observeEnabledHabits(),
            habitDao.observeHabitLogsForDay(epochDay)
        ) { habits, logs ->
            val logMap = logs.associateBy { it.habitId }
            habits.map { habit ->
                val log = logMap[habit.id]
                HabitWithProgress(
                    habit = habit,
                    progressCount = log?.progressCount ?: 0,
                    completed = log?.completed ?: false
                )
            }
        }
    }

    fun observeAzkaarForDay(epochDay: Long): Flow<List<AzkaarWithProgress>> {
        return combine(
            azkaarDao.observeAllAzkaar(),
            azkaarDao.observeZikrLogsForDay(epochDay)
        ) { items, logs ->
            val logMap = logs.associateBy { it.azkaarId }
            items.map { item ->
                val log = logMap[item.id]
                AzkaarWithProgress(
                    azkaar = item,
                    currentCount = log?.currentCount ?: 0,
                    targetCount = log?.targetCount ?: item.dailyTarget,
                    completed = log?.completed ?: false
                )
            }
        }
    }

    suspend fun markSalahCompleted(
        epochDay: Long,
        prayer: PrayerType,
        status: SalahStatus,
        verificationMethod: VerificationMethod = VerificationMethod.TAP
    ): SalahCompletionResult {
        val beforeLogs = salahLogDao.getAllLogsOnce()
        val prevStreak = computeCurrentSalahStreak(beforeLogs)

        salahLogDao.upsertLog(
            SalahLogEntity(
                dateEpochDay = epochDay,
                prayerType = prayer.name,
                status = status.name,
                loggedAtMillis = System.currentTimeMillis(),
                verificationMethod = verificationMethod.name
            )
        )

        val sourceKey = "SALAH_${epochDay}_${prayer.name}"
        var plantedLabel: String? = null
        if (status.isCompleted) {
            if (gardenDao.getBySourceKey(sourceKey) == null) {
                val existingCount = gardenDao.getAllGardenItemsOnce().size
                val treeSpecies = pickTreeSpecies(prayer, existingCount)
                val (px, py) = deterministicPlot(sourceKey, isTree = true, index = existingCount)
                gardenDao.insertItem(
                    GardenItemEntity(
                        sourceType = GardenSourceType.SALAH.name,
                        sourceKey = sourceKey,
                        label = "${prayer.displayName} Salah",
                        species = treeSpecies.name,
                        plotX = px,
                        plotY = py,
                        plantedAtMillis = System.currentTimeMillis()
                    )
                )
                plantedLabel = treeSpecies.label
            }
        } else {
            gardenDao.deleteBySourceKey(sourceKey)
        }

        val afterLogs = salahLogDao.getAllLogsOnce()
        val newStreak = computeCurrentSalahStreak(afterLogs)
        preferencesRepo.updateBestSalahStreakIfHigher(newStreak)
        val gardenTotal = gardenDao.getAllGardenItemsOnce().size

        return SalahCompletionResult(
            prayer = prayer,
            previousStreak = prevStreak,
            newStreak = newStreak,
            streakIncremented = status.isCompleted && newStreak >= prevStreak,
            plantedSpeciesLabel = plantedLabel,
            gardenTotalCount = gardenTotal
        )
    }

    suspend fun toggleHabitCompletion(epochDay: Long, habit: HabitEntity): String? {
        val existing = habitDao.getHabitLog(epochDay, habit.id)
        val currentlyCompleted = existing?.completed ?: false
        val newCompleted = !currentlyCompleted
        val newProgress = if (newCompleted) habit.targetCount else 0

        habitDao.upsertHabitLog(
            HabitLogEntity(
                dateEpochDay = epochDay,
                habitId = habit.id,
                progressCount = newProgress,
                completed = newCompleted,
                completedAtMillis = System.currentTimeMillis()
            )
        )

        val sourceKey = "HABIT_${epochDay}_${habit.id}"
        return if (newCompleted) {
            if (gardenDao.getBySourceKey(sourceKey) == null) {
                val existingCount = gardenDao.getAllGardenItemsOnce().size
                val species = pickFlowerSpecies(existingCount)
                val (px, py) = deterministicPlot(sourceKey, isTree = false, index = existingCount)
                gardenDao.insertItem(
                    GardenItemEntity(
                        sourceType = GardenSourceType.HABIT.name,
                        sourceKey = sourceKey,
                        label = habit.title,
                        species = species.name,
                        plotX = px,
                        plotY = py,
                        plantedAtMillis = System.currentTimeMillis()
                    )
                )
                species.label
            } else null
        } else {
            gardenDao.deleteBySourceKey(sourceKey)
            null
        }
    }

    suspend fun incrementHabitByCatalogKey(epochDay: Long, catalogKey: String) {
        val habit = habitDao.getAllHabitsOnce().firstOrNull { it.catalogKey == catalogKey } ?: return
        val existing = habitDao.getHabitLog(epochDay, habit.id)
        if (existing?.completed == true) return
        val nextCount = ((existing?.progressCount ?: 0) + 1).coerceAtMost(habit.targetCount)
        val done = nextCount >= habit.targetCount
        habitDao.upsertHabitLog(
            HabitLogEntity(
                dateEpochDay = epochDay,
                habitId = habit.id,
                progressCount = nextCount,
                completed = done,
                completedAtMillis = System.currentTimeMillis()
            )
        )
        if (done) {
            val sourceKey = "HABIT_${epochDay}_${habit.id}"
            if (gardenDao.getBySourceKey(sourceKey) == null) {
                val existingCount = gardenDao.getAllGardenItemsOnce().size
                val species = pickFlowerSpecies(existingCount)
                val (px, py) = deterministicPlot(sourceKey, isTree = false, index = existingCount)
                gardenDao.insertItem(
                    GardenItemEntity(
                        sourceType = GardenSourceType.HABIT.name,
                        sourceKey = sourceKey,
                        label = habit.title,
                        species = species.name,
                        plotX = px,
                        plotY = py,
                        plantedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun setHabitEnabled(habitId: Long, enabled: Boolean) {
        habitDao.setHabitEnabled(habitId, enabled)
    }

    suspend fun addCustomHabit(
        title: String,
        description: String,
        category: HabitCategory,
        targetCount: Int,
        unit: String
    ) {
        habitDao.upsertHabit(
            HabitEntity(
                catalogKey = "custom_${System.currentTimeMillis()}",
                title = title.trim(),
                description = description.trim().ifEmpty { "Personal daily good deed" },
                category = category.name,
                targetCount = targetCount.coerceIn(1, 500),
                unit = unit.trim().ifEmpty { "time" },
                isEnabled = true,
                isCustom = true
            )
        )
    }

    suspend fun deleteCustomHabit(habitId: Long) {
        habitDao.deleteHabit(habitId)
    }

    suspend fun incrementZikr(epochDay: Long, azkaar: AzkaarEntity, delta: Int = 1): String? {
        val existing = azkaarDao.getZikrLog(epochDay, azkaar.id)
        val target = existing?.targetCount ?: azkaar.dailyTarget
        val prevCount = existing?.currentCount ?: 0
        val nextCount = (prevCount + delta).coerceAtLeast(0)
        val wasCompleted = existing?.completed ?: false
        val isNowCompleted = nextCount >= target

        azkaarDao.upsertZikrLog(
            ZikrLogEntity(
                dateEpochDay = epochDay,
                azkaarId = azkaar.id,
                currentCount = nextCount,
                targetCount = target,
                completed = isNowCompleted,
                updatedAtMillis = System.currentTimeMillis()
            )
        )

        var plantedLabel: String? = null
        if (isNowCompleted && !wasCompleted) {
            val sourceKey = "ZIKR_${epochDay}_${azkaar.id}"
            if (gardenDao.getBySourceKey(sourceKey) == null) {
                val existingCount = gardenDao.getAllGardenItemsOnce().size
                val species = pickFlowerSpecies(existingCount)
                val (px, py) = deterministicPlot(sourceKey, isTree = false, index = existingCount)
                gardenDao.insertItem(
                    GardenItemEntity(
                        sourceType = GardenSourceType.ZIKR.name,
                        sourceKey = sourceKey,
                        label = azkaar.title,
                        species = species.name,
                        plotX = px,
                        plotY = py,
                        plantedAtMillis = System.currentTimeMillis()
                    )
                )
                plantedLabel = species.label
            }
            // Also advance the daily Adhkar habit if enabled
            incrementHabitByCatalogKey(epochDay, "morning_evening_adhkar")
        }
        return plantedLabel
    }

    suspend fun resetZikrForDay(epochDay: Long, azkaar: AzkaarEntity) {
        azkaarDao.upsertZikrLog(
            ZikrLogEntity(
                dateEpochDay = epochDay,
                azkaarId = azkaar.id,
                currentCount = 0,
                targetCount = azkaar.dailyTarget,
                completed = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        gardenDao.deleteBySourceKey("ZIKR_${epochDay}_${azkaar.id}")
    }

    suspend fun addCustomAzkaar(
        title: String,
        arabicText: String,
        transliteration: String,
        translation: String,
        dailyTarget: Int
    ): Long {
        return azkaarDao.upsertAzkaar(
            AzkaarEntity(
                catalogKey = "custom_zikr_${System.currentTimeMillis()}",
                title = title.trim(),
                arabicText = arabicText.trim().ifEmpty { title.trim() },
                transliteration = transliteration.trim(),
                translation = translation.trim(),
                sourceReference = "Personal Zikr",
                category = "Custom",
                dailyTarget = dailyTarget.coerceIn(1, 10000),
                isCustom = true,
                isFavorite = true
            )
        )
    }

    suspend fun toggleAzkaarFavorite(id: Long, favorite: Boolean) {
        azkaarDao.setFavorite(id, favorite)
    }

    suspend fun deleteCustomAzkaar(id: Long) {
        azkaarDao.deleteAzkaar(id)
    }

    companion object {
        fun computeCurrentSalahStreak(logs: List<SalahLogEntity>): Int {
            val completedSlots = logs.mapNotNull { log ->
                val prayer = runCatching { PrayerType.valueOf(log.prayerType) }.getOrNull() ?: return@mapNotNull null
                val status = runCatching { SalahStatus.valueOf(log.status) }.getOrNull() ?: return@mapNotNull null
                if (status.isCompleted) log.dateEpochDay * 5L + prayer.orderIndex else null
            }.toHashSet()

            if (completedSlots.isEmpty()) return 0
            val latestSlot = completedSlots.max()
            var streak = 0
            var cursor = latestSlot
            while (completedSlots.contains(cursor)) {
                streak++
                cursor--
            }
            return streak
        }

        fun computeBestSalahStreak(logs: List<SalahLogEntity>): Int {
            val completedSlots = logs.mapNotNull { log ->
                val prayer = runCatching { PrayerType.valueOf(log.prayerType) }.getOrNull() ?: return@mapNotNull null
                val status = runCatching { SalahStatus.valueOf(log.status) }.getOrNull() ?: return@mapNotNull null
                if (status.isCompleted) log.dateEpochDay * 5L + prayer.orderIndex else null
            }.sorted()

            if (completedSlots.isEmpty()) return 0
            var best = 1
            var current = 1
            for (i in 1 until completedSlots.size) {
                if (completedSlots[i] == completedSlots[i - 1] + 1L) {
                    current++
                    if (current > best) best = current
                } else {
                    current = 1
                }
            }
            return best
        }

        private fun pickTreeSpecies(prayer: PrayerType, count: Int): GardenSpecies {
            return when (prayer) {
                PrayerType.FAJR -> GardenSpecies.OLIVE_TREE
                PrayerType.DHUHR -> GardenSpecies.DATE_PALM
                PrayerType.ASR -> GardenSpecies.FIG_TREE
                PrayerType.MAGHRIB -> GardenSpecies.CYPRESS
                PrayerType.ISHA -> if (count % 2 == 0) GardenSpecies.OLIVE_TREE else GardenSpecies.CYPRESS
            }
        }

        private fun pickFlowerSpecies(count: Int): GardenSpecies {
            val flowers = listOf(
                GardenSpecies.JASMINE,
                GardenSpecies.ROSE_BUSH,
                GardenSpecies.POMEGRANATE_BLOOM,
                GardenSpecies.WILDFLOWER
            )
            return flowers[abs(count) % flowers.size]
        }

        private fun deterministicPlot(sourceKey: String, isTree: Boolean, index: Int): Pair<Float, Float> {
            val hash = abs(sourceKey.hashCode())
            val golden = (index * 0.6180339887f) % 1f
            val x = (0.08f + golden * 0.84f).coerceIn(0.08f, 0.92f)
            val y = if (isTree) {
                0.20f + ((hash % 45) / 100f)
            } else {
                0.50f + ((hash % 38) / 100f)
            }.coerceIn(0.18f, 0.90f)
            return x to y
        }
    }
}
