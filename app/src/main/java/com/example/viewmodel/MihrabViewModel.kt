package com.example.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MihrabApplication
import com.example.blocker.PrayerMatMatcher
import com.example.data.backup.BackupSummary
import com.example.data.backup.MihrabBackupSnapshot
import com.example.data.local.AzkaarEntity
import com.example.data.local.BlockedAppEntity
import com.example.data.local.GardenItemEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.SalahLogEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AccentOverride
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontOption
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.GardenTier
import com.example.data.model.HabitCategory
import com.example.data.model.InstalledAppInfo
import com.example.data.model.LockMode
import com.example.data.model.LockOverlayStyle
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.model.SurfaceFinishMode
import com.example.data.model.UiFontOption
import com.example.data.model.VerificationMethod
import com.example.data.repo.AzkaarWithProgress
import com.example.data.repo.HabitWithProgress
import com.example.data.repo.SalahCompletionResult
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerScheduler
import com.example.prayer.PrayerTimeCalculator
import com.example.widget.MihrabWidgetUpdater
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

data class PendingRestoreState(
    val snapshot: MihrabBackupSnapshot,
    val summary: BackupSummary
)

class MihrabViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MihrabApplication
    private val prefsRepo = app.container.preferencesRepository
    private val salahRepo = app.container.salahRepository
    private val blockerDao = app.container.database.blockerDao()
    private val backupManager = app.container.backupManager

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _currentEpochDay = MutableStateFlow(PrayerTimeCalculator.epochDayFor())

    val todayEpochDay: Long
        get() = _currentEpochDay.value

    val allSalahLogs: StateFlow<List<SalahLogEntity>> = salahRepo.allSalahLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHabits: StateFlow<List<HabitEntity>> = salahRepo.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHabitLogs: StateFlow<List<HabitLogEntity>> = salahRepo.allHabitLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayHabits: StateFlow<List<HabitWithProgress>> = salahRepo.observeHabitsForDay(todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayAzkaar: StateFlow<List<AzkaarWithProgress>> = salahRepo.observeAzkaarForDay(todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gardenItems: StateFlow<List<GardenItemEntity>> = salahRepo.gardenItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedApps: StateFlow<List<BlockedAppEntity>> = blockerDao.observeBlockedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _streakCelebration = MutableStateFlow<SalahCompletionResult?>(null)
    val streakCelebration: StateFlow<SalahCompletionResult?> = _streakCelebration.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _pendingRestore = MutableStateFlow<PendingRestoreState?>(null)
    val pendingRestore: StateFlow<PendingRestoreState?> = _pendingRestore.asStateFlow()

    val dailyPrayerTimes: StateFlow<DailyPrayerTimes> = combine(preferences, _currentEpochDay) { prefs, _ ->
        val cal = Calendar.getInstance()
        val method = runCatching { CalculationMethod.valueOf(prefs.calculationMethod) }
            .getOrDefault(CalculationMethod.MWL)
        val madhab = runCatching { AsrMadhab.valueOf(prefs.asrMadhab) }
            .getOrDefault(AsrMadhab.SHAFI)
        PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            method = method,
            madhab = madhab
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerTimeCalculator.calculateForDate(
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH),
            Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
            21.4225,
            39.8262,
            CalculationMethod.MWL,
            AsrMadhab.SHAFI
        )
    )

    val currentSalahStreak: StateFlow<Int> = allSalahLogs.combine(preferences) { logs, _ ->
        SalahRepository.computeCurrentSalahStreak(logs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val gardenTier: StateFlow<GardenTier> = currentSalahStreak.combine(preferences) { current, prefs ->
        val effective = maxOf(current, prefs.bestSalahStreak)
        GardenTier.forStreak(effective)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GardenTier.SPROUT_COURTYARD)

    init {
        viewModelScope.launch {
            salahRepo.ensureSeeded()
            loadInstalledLauncherApps()
        }
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val today = PrayerTimeCalculator.epochDayFor()
                if (today != _currentEpochDay.value) {
                    _currentEpochDay.value = today
                }
            }
        }
    }

    fun dismissStreakCelebration() {
        _streakCelebration.value = null
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun postStatusBanner(message: String) {
        _statusBanner.value = message
    }

    fun logSalah(
        epochDay: Long,
        prayer: PrayerType,
        status: SalahStatus,
        verificationMethod: VerificationMethod = VerificationMethod.TAP
    ) {
        viewModelScope.launch {
            val result = salahRepo.markSalahCompleted(epochDay, prayer, status, verificationMethod)
            if (status.isCompleted) {
                _streakCelebration.value = result
            }
            val active = preferences.value.activeLockPrayer
            if (status.isCompleted && active == prayer.name && epochDay == preferences.value.activeLockDateEpochDay) {
                prefsRepo.setActiveLock(null, 0L)
                com.example.blocker.AppLockForegroundService.stop(getApplication())
            }
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun toggleHabit(epochDay: Long, habit: HabitEntity) {
        viewModelScope.launch {
            val planted = salahRepo.toggleHabitCompletion(epochDay, habit)
            if (planted != null) {
                _statusBanner.value = "${habit.title} completed • +1 $planted planted in your Garden"
            }
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setHabitEnabled(habitId: Long, enabled: Boolean) {
        viewModelScope.launch {
            salahRepo.setHabitEnabled(habitId, enabled)
        }
    }

    fun addCustomHabit(
        title: String,
        description: String,
        category: HabitCategory,
        targetCount: Int,
        unit: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            salahRepo.addCustomHabit(title, description, category, targetCount, unit)
            _statusBanner.value = "Added \"$title\" to your Good Deeds"
        }
    }

    fun deleteCustomHabit(habitId: Long) {
        viewModelScope.launch {
            salahRepo.deleteCustomHabit(habitId)
        }
    }

    fun incrementZikr(azkaar: AzkaarEntity, delta: Int = 1) {
        viewModelScope.launch {
            val planted = salahRepo.incrementZikr(todayEpochDay, azkaar, delta)
            if (planted != null) {
                _statusBanner.value = "Daily goal complete for ${azkaar.title} • +1 $planted planted!"
            }
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun resetZikr(azkaar: AzkaarEntity) {
        viewModelScope.launch {
            salahRepo.resetZikrForDay(todayEpochDay, azkaar)
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun addCustomAzkaar(
        title: String,
        arabicText: String,
        transliteration: String,
        translation: String,
        dailyTarget: Int
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            salahRepo.addCustomAzkaar(title, arabicText, transliteration, translation, dailyTarget)
            _statusBanner.value = "Custom Zikr \"$title\" added"
        }
    }

    fun toggleAzkaarFavorite(azkaar: AzkaarEntity) {
        viewModelScope.launch {
            salahRepo.toggleAzkaarFavorite(azkaar.id, !azkaar.isFavorite)
        }
    }

    fun deleteCustomAzkaar(id: Long) {
        viewModelScope.launch {
            salahRepo.deleteCustomAzkaar(id)
        }
    }

    fun toggleAppBlocked(appInfo: InstalledAppInfo, block: Boolean) {
        viewModelScope.launch {
            blockerDao.upsertBlockedApp(
                BlockedAppEntity(
                    packageName = appInfo.packageName,
                    appLabel = appInfo.appName,
                    isBlocked = block
                )
            )
        }
    }

    fun setBlockerEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBlockerEnabled(enabled) }
    }

    fun setLockMode(mode: LockMode) {
        viewModelScope.launch { prefsRepo.setLockMode(mode) }
    }

    fun toggleLockedPrayer(prayer: PrayerType) {
        viewModelScope.launch { prefsRepo.toggleLockedPrayer(prayer) }
    }

    fun setRequireMatForHardLock(requireMat: Boolean) {
        viewModelScope.launch { prefsRepo.setRequireMatForHardLock(requireMat) }
    }

    fun savePrayerMatFromUri(uri: Uri) {
        viewModelScope.launch {
            PrayerMatMatcher.saveReferenceFromUri(getApplication(), uri).fold(
                onSuccess = { (path, sig) ->
                    prefsRepo.setPrayerMatReference(path, sig)
                    _statusBanner.value = "Reference prayer mat saved for Hard Lock verification"
                },
                onFailure = { e ->
                    _statusBanner.value = "Could not save prayer mat photo: ${e.message}"
                }
            )
        }
    }

    fun clearPrayerMatReference() {
        viewModelScope.launch {
            prefsRepo.setPrayerMatReference(null, null)
            prefsRepo.setRequireMatForHardLock(false)
        }
    }

    fun setThemePreset(preset: AppThemePreset) {
        viewModelScope.launch { prefsRepo.setThemePreset(preset) }
    }

    fun setDarkModeOverride(override: Boolean?) {
        viewModelScope.launch { prefsRepo.setDarkModeOverride(override) }
    }

    fun setSurfaceFinishMode(mode: SurfaceFinishMode) {
        viewModelScope.launch { prefsRepo.setSurfaceFinishMode(mode) }
    }

    fun setAccentOverride(accent: AccentOverride) {
        viewModelScope.launch { prefsRepo.setAccentOverride(accent) }
    }

    fun setGradientIntensity(intensity: Float) {
        viewModelScope.launch { prefsRepo.setGradientIntensity(intensity) }
    }

    fun setCardCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch { prefsRepo.setCardCornerRadiusDp(radiusDp) }
    }

    fun setLockOverlayStyle(style: LockOverlayStyle) {
        viewModelScope.launch { prefsRepo.setLockOverlayStyle(style) }
    }

    fun setUiFont(font: UiFontOption) {
        viewModelScope.launch { prefsRepo.setUiFont(font) }
    }

    fun setArabicFont(font: ArabicFontOption) {
        viewModelScope.launch { prefsRepo.setArabicFont(font) }
    }

    fun setFontSizes(arabicSp: Float, translationSp: Float) {
        viewModelScope.launch { prefsRepo.setFontSizes(arabicSp, translationSp) }
    }

    fun setShowTranslationInReader(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTranslationInReader(show) }
    }

    fun setCircleDisplayName(name: String) {
        viewModelScope.launch { prefsRepo.setCircleDisplayName(name) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
            PrayerScheduler.scheduleUpcomingPrayers(getApplication())
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        viewModelScope.launch {
            prefsRepo.setAsrMadhab(madhab)
            PrayerScheduler.scheduleUpcomingPrayers(getApplication())
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun setNotifications(enabled: Boolean, minutesBefore: Int) {
        viewModelScope.launch {
            prefsRepo.setNotifications(enabled, minutesBefore)
            PrayerScheduler.scheduleUpcomingPrayers(getApplication())
        }
    }

    fun setManualLocation(lat: Double, lon: Double, city: String) {
        viewModelScope.launch {
            prefsRepo.updateLocation(lat, lon, city)
            PrayerScheduler.scheduleUpcomingPrayers(getApplication())
            MihrabWidgetUpdater.updateAllWidgets(getApplication())
            _statusBanner.value = "Prayer times updated for $city"
        }
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
        fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    viewModelScope.launch {
                        val city = reverseGeocodeCity(location.latitude, location.longitude)
                        prefsRepo.updateLocation(location.latitude, location.longitude, city)
                        PrayerScheduler.scheduleUpcomingPrayers(getApplication())
                        MihrabWidgetUpdater.updateAllWidgets(getApplication())
                        _statusBanner.value = "Location updated to $city"
                    }
                } else {
                    _statusBanner.value = "Location unavailable right now — pick a city manually below."
                }
            }
            .addOnFailureListener {
                _statusBanner.value = "Could not detect GPS location — you can select a city manually."
            }
    }

    private suspend fun reverseGeocodeCity(lat: Double, lon: Double): String = withContext(Dispatchers.IO) {
        runCatching {
            val geocoder = Geocoder(getApplication(), Locale.getDefault())
            @Suppress("DEPRECATION")
            val list = geocoder.getFromLocation(lat, lon, 1)
            val addr = list?.firstOrNull()
            listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.countryName)
                .joinToString(", ")
                .ifBlank { "%.2f, %.2f".format(lat, lon) }
        }.getOrDefault("%.2f, %.2f".format(lat, lon))
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.exportToUri(uri).fold(
                onSuccess = { summary ->
                    _statusBanner.value =
                        "Backup saved: ${summary.salahLogCount} salah logs, ${summary.gardenItemCount} garden plants, ${summary.zikrLogCount} zikr logs"
                },
                onFailure = { e ->
                    _statusBanner.value = "Export failed: ${e.message}"
                }
            )
        }
    }

    fun previewRestoreBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.previewFromUri(uri).fold(
                onSuccess = { (snap, summary) ->
                    _pendingRestore.value = PendingRestoreState(snap, summary)
                },
                onFailure = { e ->
                    _statusBanner.value = "Could not read backup: ${e.message}"
                }
            )
        }
    }

    fun confirmRestoreBackup() {
        val pending = _pendingRestore.value ?: return
        viewModelScope.launch {
            backupManager.restoreSnapshot(pending.snapshot).fold(
                onSuccess = { summary ->
                    _pendingRestore.value = null
                    PrayerScheduler.scheduleUpcomingPrayers(getApplication())
                    MihrabWidgetUpdater.updateAllWidgets(getApplication())
                    _statusBanner.value =
                        "Restored ${summary.salahLogCount} salah logs & ${summary.gardenItemCount} garden items"
                },
                onFailure = { e ->
                    _pendingRestore.value = null
                    _statusBanner.value = "Restore failed: ${e.message}"
                }
            )
        }
    }

    fun dismissPendingRestore() {
        _pendingRestore.value = null
    }

    fun loadInstalledLauncherApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
            val selfPkg = getApplication<Application>().packageName
            val apps = resolveInfos
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == selfPkg) return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString() ?: pkg
                    InstalledAppInfo(pkg, label)
                }
                .distinctBy { it.packageName }
                .sortedBy { it.appName.lowercase() }
            _installedApps.update { apps }
        }
    }
}
