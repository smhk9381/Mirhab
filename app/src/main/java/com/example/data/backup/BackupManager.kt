package com.example.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AzkaarEntity
import com.example.data.local.BlockedAppEntity
import com.example.data.local.GardenItemEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.MihrabDatabase
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.QuranNoteEntity
import com.example.data.local.SalahLogEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ZikrLogEntity
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class MihrabBackupSnapshot(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val preferences: UserPreferences,
    val salahLogs: List<SalahLogEntity>,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val azkaarItems: List<AzkaarEntity>,
    val zikrLogs: List<ZikrLogEntity>,
    val gardenItems: List<GardenItemEntity>,
    val quranBookmarks: List<QuranBookmarkEntity>,
    val quranNotes: List<QuranNoteEntity>,
    val blockedApps: List<BlockedAppEntity>
)

data class BackupSummary(
    val salahLogCount: Int,
    val habitCount: Int,
    val habitLogCount: Int,
    val azkaarCount: Int,
    val zikrLogCount: Int,
    val gardenItemCount: Int,
    val bookmarkCount: Int,
    val noteCount: Int,
    val exportedAtMillis: Long
)

class BackupManager(
    private val context: Context,
    private val database: MihrabDatabase,
    private val preferencesRepo: UserPreferencesRepository
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(MihrabBackupSnapshot::class.java).indent("  ")

    suspend fun exportToUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = preferencesRepo.getPreferencesOnce()
            val snapshot = MihrabBackupSnapshot(
                schemaVersion = 1,
                exportedAtMillis = System.currentTimeMillis(),
                preferences = prefs,
                salahLogs = database.salahLogDao().getAllLogsOnce(),
                habits = database.habitDao().getAllHabitsOnce(),
                habitLogs = database.habitDao().getAllHabitLogsOnce(),
                azkaarItems = database.azkaarDao().getAllAzkaarOnce(),
                zikrLogs = database.azkaarDao().getAllZikrLogsOnce(),
                gardenItems = database.gardenDao().getAllGardenItemsOnce(),
                quranBookmarks = database.quranStudyDao().getAllBookmarksOnce(),
                quranNotes = database.quranStudyDao().getAllNotesOnce(),
                blockedApps = database.blockerDao().getAllAppsOnce()
            )
            val json = adapter.toJson(snapshot)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Could not open backup destination file")

            BackupSummary(
                salahLogCount = snapshot.salahLogs.size,
                habitCount = snapshot.habits.size,
                habitLogCount = snapshot.habitLogs.size,
                azkaarCount = snapshot.azkaarItems.size,
                zikrLogCount = snapshot.zikrLogs.size,
                gardenItemCount = snapshot.gardenItems.size,
                bookmarkCount = snapshot.quranBookmarks.size,
                noteCount = snapshot.quranNotes.size,
                exportedAtMillis = snapshot.exportedAtMillis
            )
        }
    }

    suspend fun previewFromUri(uri: Uri): Result<Pair<MihrabBackupSnapshot, BackupSummary>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Could not read selected backup file")
                val snapshot = adapter.fromJson(raw) ?: error("Invalid Mihrab backup format")
                val summary = BackupSummary(
                    salahLogCount = snapshot.salahLogs.size,
                    habitCount = snapshot.habits.size,
                    habitLogCount = snapshot.habitLogs.size,
                    azkaarCount = snapshot.azkaarItems.size,
                    zikrLogCount = snapshot.zikrLogs.size,
                    gardenItemCount = snapshot.gardenItems.size,
                    bookmarkCount = snapshot.quranBookmarks.size,
                    noteCount = snapshot.quranNotes.size,
                    exportedAtMillis = snapshot.exportedAtMillis
                )
                snapshot to summary
            }
        }

    suspend fun restoreSnapshot(snapshot: MihrabBackupSnapshot): Result<BackupSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                database.withTransaction {
                    database.salahLogDao().deleteAll()
                    database.salahLogDao().insertAll(snapshot.salahLogs)

                    database.habitDao().deleteAllHabitLogs()
                    database.habitDao().deleteAllHabits()
                    database.habitDao().insertAllHabits(snapshot.habits)
                    database.habitDao().insertAllHabitLogs(snapshot.habitLogs)

                    database.azkaarDao().deleteAllZikrLogs()
                    database.azkaarDao().deleteAllAzkaar()
                    database.azkaarDao().insertAllAzkaar(snapshot.azkaarItems)
                    database.azkaarDao().insertAllZikrLogs(snapshot.zikrLogs)

                    database.gardenDao().deleteAll()
                    database.gardenDao().insertAll(snapshot.gardenItems)

                    database.quranStudyDao().deleteAllBookmarks()
                    database.quranStudyDao().insertAllBookmarks(snapshot.quranBookmarks)

                    database.quranStudyDao().deleteAllNotes()
                    database.quranStudyDao().insertAllNotes(snapshot.quranNotes)

                    database.blockerDao().deleteAll()
                    database.blockerDao().insertAll(snapshot.blockedApps)
                }
                preferencesRepo.restoreFromBackup(snapshot.preferences)

                BackupSummary(
                    salahLogCount = snapshot.salahLogs.size,
                    habitCount = snapshot.habits.size,
                    habitLogCount = snapshot.habitLogs.size,
                    azkaarCount = snapshot.azkaarItems.size,
                    zikrLogCount = snapshot.zikrLogs.size,
                    gardenItemCount = snapshot.gardenItems.size,
                    bookmarkCount = snapshot.quranBookmarks.size,
                    noteCount = snapshot.quranNotes.size,
                    exportedAtMillis = snapshot.exportedAtMillis
                )
            }
        }
}
