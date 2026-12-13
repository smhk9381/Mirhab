package com.example

import android.app.Application
import com.example.data.backup.BackupManager
import com.example.data.local.MihrabDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerScheduler
import com.example.quran.QuranApiService
import com.example.quran.QuranAssetRepository
import com.example.quran.QuranAudioController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: MihrabDatabase = MihrabDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val salahRepository: SalahRepository = SalahRepository(
        salahLogDao = database.salahLogDao(),
        habitDao = database.habitDao(),
        azkaarDao = database.azkaarDao(),
        gardenDao = database.gardenDao(),
        preferencesRepo = preferencesRepository
    )
    val quranApiService: QuranApiService = QuranApiService.create()
    val quranRepository: QuranAssetRepository = QuranAssetRepository(
        context = application,
        studyDao = database.quranStudyDao(),
        apiService = quranApiService
    )
    val quranAudioController: QuranAudioController = QuranAudioController(application)
    val backupManager: BackupManager = BackupManager(
        context = application,
        database = database,
        preferencesRepo = preferencesRepository
    )
}

class MihrabApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        PrayerScheduler.ensureNotificationChannels(this)
        appScope.launch {
            container.salahRepository.ensureSeeded()
            container.quranRepository.getAllSurahs()
            PrayerScheduler.scheduleUpcomingPrayers(this@MihrabApplication)
        }
    }
}
