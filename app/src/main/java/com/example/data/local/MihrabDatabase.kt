package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SalahLogEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        AzkaarEntity::class,
        ZikrLogEntity::class,
        GardenItemEntity::class,
        QuranBookmarkEntity::class,
        QuranNoteEntity::class,
        QuranTranslationEntity::class,
        TranslationEditionEntity::class,
        BlockedAppEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MihrabDatabase : RoomDatabase() {
    abstract fun salahLogDao(): SalahLogDao
    abstract fun habitDao(): HabitDao
    abstract fun azkaarDao(): AzkaarDao
    abstract fun gardenDao(): GardenDao
    abstract fun quranStudyDao(): QuranStudyDao
    abstract fun blockerDao(): BlockerDao

    companion object {
        @Volatile
        private var INSTANCE: MihrabDatabase? = null

        fun getInstance(context: Context): MihrabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MihrabDatabase::class.java,
                    "mihrab_sanctuary.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
