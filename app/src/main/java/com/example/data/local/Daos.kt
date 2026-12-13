package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SalahLogDao {
    @Query("SELECT * FROM salah_logs ORDER BY dateEpochDay DESC")
    fun observeAllLogs(): Flow<List<SalahLogEntity>>

    @Query("SELECT * FROM salah_logs WHERE dateEpochDay = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<SalahLogEntity>>

    @Query("SELECT * FROM salah_logs ORDER BY dateEpochDay ASC")
    suspend fun getAllLogsOnce(): List<SalahLogEntity>

    @Query("SELECT * FROM salah_logs WHERE dateEpochDay = :epochDay AND prayerType = :prayerType LIMIT 1")
    suspend fun getLog(epochDay: Long, prayerType: String): SalahLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: SalahLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SalahLogEntity>)

    @Query("DELETE FROM salah_logs")
    suspend fun deleteAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY isCustom ASC, id ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE isEnabled = 1 ORDER BY isCustom ASC, id ASC")
    fun observeEnabledHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun getHabitCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllHabits(habits: List<HabitEntity>)

    @Query("UPDATE habits SET isEnabled = :enabled WHERE id = :habitId")
    suspend fun setHabitEnabled(habitId: Long, enabled: Boolean)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: Long)

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    fun observeAllHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :epochDay")
    fun observeHabitLogsForDay(epochDay: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllHabitLogsOnce(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :epochDay AND habitId = :habitId LIMIT 1")
    suspend fun getHabitLog(epochDay: Long, habitId: Long): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllHabitLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs")
    suspend fun deleteAllHabitLogs()

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()
}

@Dao
interface AzkaarDao {
    @Query("SELECT * FROM azkaar_items ORDER BY isFavorite DESC, isCustom ASC, id ASC")
    fun observeAllAzkaar(): Flow<List<AzkaarEntity>>

    @Query("SELECT * FROM azkaar_items")
    suspend fun getAllAzkaarOnce(): List<AzkaarEntity>

    @Query("SELECT COUNT(*) FROM azkaar_items")
    suspend fun getAzkaarCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAzkaar(item: AzkaarEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAzkaar(items: List<AzkaarEntity>)

    @Query("UPDATE azkaar_items SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM azkaar_items WHERE id = :id")
    suspend fun deleteAzkaar(id: Long)

    @Query("SELECT * FROM zikr_logs WHERE dateEpochDay = :epochDay")
    fun observeZikrLogsForDay(epochDay: Long): Flow<List<ZikrLogEntity>>

    @Query("SELECT * FROM zikr_logs ORDER BY dateEpochDay DESC")
    fun observeAllZikrLogs(): Flow<List<ZikrLogEntity>>

    @Query("SELECT * FROM zikr_logs")
    suspend fun getAllZikrLogsOnce(): List<ZikrLogEntity>

    @Query("SELECT * FROM zikr_logs WHERE dateEpochDay = :epochDay AND azkaarId = :azkaarId LIMIT 1")
    suspend fun getZikrLog(epochDay: Long, azkaarId: Long): ZikrLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertZikrLog(log: ZikrLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllZikrLogs(logs: List<ZikrLogEntity>)

    @Query("DELETE FROM zikr_logs")
    suspend fun deleteAllZikrLogs()

    @Query("DELETE FROM azkaar_items")
    suspend fun deleteAllAzkaar()
}

@Dao
interface GardenDao {
    @Query("SELECT * FROM garden_items ORDER BY plantedAtMillis ASC")
    fun observeAllGardenItems(): Flow<List<GardenItemEntity>>

    @Query("SELECT * FROM garden_items ORDER BY plantedAtMillis ASC")
    suspend fun getAllGardenItemsOnce(): List<GardenItemEntity>

    @Query("SELECT * FROM garden_items WHERE sourceKey = :sourceKey LIMIT 1")
    suspend fun getBySourceKey(sourceKey: String): GardenItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: GardenItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GardenItemEntity>)

    @Query("DELETE FROM garden_items WHERE sourceKey = :sourceKey")
    suspend fun deleteBySourceKey(sourceKey: String)

    @Query("DELETE FROM garden_items")
    suspend fun deleteAll()
}

@Dao
interface QuranStudyDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getAllBookmarksOnce(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBookmarks(bookmarks: List<QuranBookmarkEntity>)

    @Query("DELETE FROM quran_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM quran_bookmarks")
    suspend fun deleteAllBookmarks()

    @Query("SELECT * FROM quran_notes ORDER BY updatedAtMillis DESC")
    fun observeNotes(): Flow<List<QuranNoteEntity>>

    @Query("SELECT * FROM quran_notes")
    suspend fun getAllNotesOnce(): List<QuranNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: QuranNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNotes(notes: List<QuranNoteEntity>)

    @Query("DELETE FROM quran_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM quran_notes")
    suspend fun deleteAllNotes()

    @Query("SELECT * FROM translation_editions ORDER BY downloadedAtMillis DESC")
    fun observeDownloadedEditions(): Flow<List<TranslationEditionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEdition(edition: TranslationEditionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslations(verses: List<QuranTranslationEntity>)

    @Query("SELECT * FROM quran_translations WHERE editionId = :editionId AND surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeSurahTranslations(editionId: String, surahNumber: Int): Flow<List<QuranTranslationEntity>>

    @Query("SELECT * FROM quran_translations WHERE editionId = :editionId AND text LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchTranslations(editionId: String, query: String): List<QuranTranslationEntity>

    @Query("DELETE FROM quran_translations WHERE editionId = :editionId")
    suspend fun deleteTranslationsForEdition(editionId: String)

    @Query("DELETE FROM translation_editions WHERE editionId = :editionId")
    suspend fun deleteEdition(editionId: String)
}

@Dao
interface BlockerDao {
    @Query("SELECT * FROM blocked_apps ORDER BY appLabel ASC")
    fun observeBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps WHERE isBlocked = 1")
    suspend fun getBlockedAppsOnce(): List<BlockedAppEntity>

    @Query("SELECT * FROM blocked_apps")
    suspend fun getAllAppsOnce(): List<BlockedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockedApp(app: BlockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(apps: List<BlockedAppEntity>)

    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun deleteApp(packageName: String)

    @Query("DELETE FROM blocked_apps")
    suspend fun deleteAll()
}
