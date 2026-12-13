package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "salah_logs",
    primaryKeys = ["dateEpochDay", "prayerType"]
)
data class SalahLogEntity(
    val dateEpochDay: Long,
    val prayerType: String,
    val status: String,
    val loggedAtMillis: Long,
    val verificationMethod: String = "TAP"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val catalogKey: String,
    val title: String,
    val description: String,
    val category: String,
    val targetCount: Int,
    val unit: String,
    val isEnabled: Boolean,
    val isCustom: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "habit_logs",
    primaryKeys = ["dateEpochDay", "habitId"]
)
data class HabitLogEntity(
    val dateEpochDay: Long,
    val habitId: Long,
    val progressCount: Int,
    val completed: Boolean,
    val completedAtMillis: Long
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "azkaar_items")
data class AzkaarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val catalogKey: String,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val sourceReference: String,
    val category: String,
    val dailyTarget: Int,
    val isCustom: Boolean,
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "zikr_logs",
    primaryKeys = ["dateEpochDay", "azkaarId"]
)
data class ZikrLogEntity(
    val dateEpochDay: Long,
    val azkaarId: Long,
    val currentCount: Int,
    val targetCount: Int,
    val completed: Boolean,
    val updatedAtMillis: Long
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "garden_items",
    indices = [Index(value = ["sourceKey"], unique = true)]
)
data class GardenItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceType: String,
    val sourceKey: String,
    val label: String,
    val species: String,
    val plotX: Float,
    val plotY: Float,
    val plantedAtMillis: Long
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val label: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "quran_notes",
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class QuranNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val noteText: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "quran_translations",
    primaryKeys = ["editionId", "surahNumber", "ayahNumber"]
)
data class QuranTranslationEntity(
    val editionId: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val text: String
)

@Entity(tableName = "translation_editions")
data class TranslationEditionEntity(
    @PrimaryKey val editionId: String,
    val name: String,
    val language: String,
    val translator: String,
    val downloadedAtMillis: Long,
    val verseCount: Int
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val isBlocked: Boolean = true
)
