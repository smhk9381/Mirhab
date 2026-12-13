package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.UserPreferences
import com.example.data.model.SalahStatus
import com.example.data.remote.LocalWorshipStatsSnapshot
import com.example.ui.screens.BlockerScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.TrackerAndGardenScreen
import com.example.ui.screens.TrackerSubTab
import com.example.ui.theme.LocalMihrabVisualStyle
import com.example.ui.theme.MihrabTheme
import com.example.ui.theme.mihrabBackdrop
import com.example.viewmodel.MihrabViewModel
import com.example.viewmodel.QuranViewModel
import com.example.widget.WidgetThemeHelper

private enum class MainDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("Today", Icons.Rounded.Home, Icons.Outlined.Home),
    QURAN("Quran", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TRACKER("Tracker", Icons.Rounded.Insights, Icons.Outlined.Insights),
    BLOCKER("Focus Lock", Icons.Rounded.Lock, Icons.Outlined.Lock),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    private val pendingOpenTab = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingOpenTab.value = intent?.getStringExtra(WidgetThemeHelper.EXTRA_OPEN_TAB)
        setContent {
            val mihrabVm: MihrabViewModel = viewModel()
            val quranVm: QuranViewModel = viewModel()
            val prefs by mihrabVm.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            val requestedTab by pendingOpenTab

            MihrabTheme(preferences = prefs) {
                MihrabMainApp(
                    mihrabVm = mihrabVm,
                    quranVm = quranVm,
                    preferences = prefs,
                    requestedTab = requestedTab,
                    onConsumedRequestedTab = { pendingOpenTab.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingOpenTab.value = intent.getStringExtra(WidgetThemeHelper.EXTRA_OPEN_TAB)
    }
}

@Composable
private fun MihrabMainApp(
    mihrabVm: MihrabViewModel,
    quranVm: QuranViewModel,
    preferences: UserPreferences,
    requestedTab: String?,
    onConsumedRequestedTab: () -> Unit
) {
    var currentDestination by rememberSaveable { mutableStateOf(MainDestination.TODAY) }
    var trackerSubTab by rememberSaveable { mutableStateOf(TrackerSubTab.GARDEN_STATS) }
    var openManageDeedsCatalog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(requestedTab) {
        when (requestedTab) {
            WidgetThemeHelper.TAB_TODAY -> {
                currentDestination = MainDestination.TODAY
                onConsumedRequestedTab()
            }
            WidgetThemeHelper.TAB_QURAN -> {
                currentDestination = MainDestination.QURAN
                onConsumedRequestedTab()
            }
            WidgetThemeHelper.TAB_TRACKER -> {
                trackerSubTab = TrackerSubTab.GARDEN_STATS
                currentDestination = MainDestination.TRACKER
                onConsumedRequestedTab()
            }
            WidgetThemeHelper.TAB_ZIKR -> {
                trackerSubTab = TrackerSubTab.ZIKR_COUNTER
                currentDestination = MainDestination.TRACKER
                onConsumedRequestedTab()
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner by mihrabVm.statusBanner.collectAsStateWithLifecycle()
    val quranMessage by quranVm.quranMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            mihrabVm.clearStatusBanner()
        }
    }
    LaunchedEffect(quranMessage) {
        quranMessage?.let {
            snackbarHostState.showSnackbar(it)
            quranVm.clearMessage()
        }
    }

    val prayerTimes by mihrabVm.dailyPrayerTimes.collectAsStateWithLifecycle()
    val salahLogs by mihrabVm.allSalahLogs.collectAsStateWithLifecycle()
    val allHabits by mihrabVm.allHabits.collectAsStateWithLifecycle()
    val allHabitLogs by mihrabVm.allHabitLogs.collectAsStateWithLifecycle()
    val todayHabits by mihrabVm.todayHabits.collectAsStateWithLifecycle()
    val todayAzkaar by mihrabVm.todayAzkaar.collectAsStateWithLifecycle()
    val gardenItems by mihrabVm.gardenItems.collectAsStateWithLifecycle()
    val currentStreak by mihrabVm.currentSalahStreak.collectAsStateWithLifecycle()
    val gardenTier by mihrabVm.gardenTier.collectAsStateWithLifecycle()
    val streakCelebration by mihrabVm.streakCelebration.collectAsStateWithLifecycle()
    val installedApps by mihrabVm.installedApps.collectAsStateWithLifecycle()
    val blockedApps by mihrabVm.blockedApps.collectAsStateWithLifecycle()
    val pendingRestore by mihrabVm.pendingRestore.collectAsStateWithLifecycle()

    val surahs by quranVm.surahs.collectAsStateWithLifecycle()
    val juzList by quranVm.juzList.collectAsStateWithLifecycle()
    val selectedSurah by quranVm.selectedSurah.collectAsStateWithLifecycle()
    val translations by quranVm.currentSurahTranslations.collectAsStateWithLifecycle()
    val downloadedEditions by quranVm.downloadedEditions.collectAsStateWithLifecycle()
    val bookmarks by quranVm.bookmarks.collectAsStateWithLifecycle()
    val notes by quranVm.notes.collectAsStateWithLifecycle()
    val searchResults by quranVm.searchResults.collectAsStateWithLifecycle()
    val isSearching by quranVm.isSearching.collectAsStateWithLifecycle()
    val downloadingEdition by quranVm.downloadingEdition.collectAsStateWithLifecycle()
    val audioDownloadProgress by quranVm.audioDownloadProgress.collectAsStateWithLifecycle()
    val playbackState by quranVm.playbackState.collectAsStateWithLifecycle()
    val activeEditionId by quranVm.activeEditionId.collectAsStateWithLifecycle()
    val activeReciterId by quranVm.activeReciterId.collectAsStateWithLifecycle()

    val visualStyle = LocalMihrabVisualStyle.current
    val navContainerColor = if (visualStyle.isGlass) {
        visualStyle.glassSurfaceColor
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .mihrabBackdrop(visualStyle)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = navContainerColor) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = navContainerColor
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                val contentModifier = Modifier
                    .weight(1f)
                    .fillMaxSize()

                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    modifier = contentModifier,
                    label = "mainNavTransition"
                ) { destination ->
                    when (destination) {
                        MainDestination.TODAY -> TodayScreen(
                            preferences = preferences,
                            prayerTimes = prayerTimes,
                            todayEpochDay = mihrabVm.todayEpochDay,
                            salahLogs = salahLogs,
                            todayHabits = todayHabits,
                            currentStreak = currentStreak,
                            streakCelebration = streakCelebration,
                            onDismissCelebration = mihrabVm::dismissStreakCelebration,
                            onLogSalah = { prayer, status ->
                                mihrabVm.logSalah(mihrabVm.todayEpochDay, prayer, status)
                            },
                            onToggleHabit = { habitWithProgress ->
                                mihrabVm.toggleHabit(mihrabVm.todayEpochDay, habitWithProgress.habit)
                            },
                            onDetectLocation = mihrabVm::detectDeviceLocation,
                            onOpenZikrCounter = {
                                trackerSubTab = TrackerSubTab.ZIKR_COUNTER
                                currentDestination = MainDestination.TRACKER
                            },
                            onManageDeeds = {
                                openManageDeedsCatalog = true
                                trackerSubTab = TrackerSubTab.GOOD_DEEDS
                                currentDestination = MainDestination.TRACKER
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                    MainDestination.QURAN -> QuranScreen(
                        preferences = preferences,
                        surahs = surahs,
                        juzList = juzList,
                        selectedSurah = selectedSurah,
                        translations = translations,
                        downloadedEditions = downloadedEditions,
                        bookmarks = bookmarks,
                        notes = notes,
                        searchResults = searchResults,
                        isSearching = isSearching,
                        downloadingEdition = downloadingEdition,
                        audioDownloadProgress = audioDownloadProgress,
                        playbackState = playbackState,
                        activeEditionId = activeEditionId,
                        activeReciterId = activeReciterId,
                        isSurahAudioCached = quranVm::isSurahAudioCached,
                        onOpenSurah = quranVm::openSurah,
                        onCloseSurah = quranVm::closeSurah,
                        onSearch = quranVm::search,
                        onToggleBookmark = quranVm::toggleBookmark,
                        onSaveNote = quranVm::saveNote,
                        onDeleteNote = quranVm::deleteNote,
                        onSelectEdition = quranVm::selectEdition,
                        onDownloadTranslation = quranVm::downloadTranslation,
                        onRemoveTranslation = quranVm::removeTranslation,
                        onSelectReciter = quranVm::selectReciter,
                        onDownloadSurahAudio = quranVm::downloadSurahAudio,
                        onPlayAyah = quranVm::playAyah,
                        onTogglePlayPause = quranVm::togglePlayPause,
                        onNextAyah = quranVm::nextAyah,
                        onPrevAyah = quranVm::previousAyah,
                        onCycleRepeat = quranVm::cycleRepeat,
                        onSetHifzRange = quranVm::setHifzRange,
                        onChangeArabicFont = mihrabVm::setArabicFont,
                        onChangeFontSizes = mihrabVm::setFontSizes,
                        onToggleShowTranslation = mihrabVm::setShowTranslationInReader,
                        onMarkQuranStudyDone = quranVm::markQuranStudyCompleted,
                        modifier = Modifier.fillMaxSize()
                    )

                    MainDestination.TRACKER -> TrackerAndGardenScreen(
                        selectedSubTab = trackerSubTab,
                        onSelectSubTab = { trackerSubTab = it },
                        todayEpochDay = mihrabVm.todayEpochDay,
                        salahLogs = salahLogs,
                        allHabits = allHabits,
                        todayHabits = todayHabits,
                        allHabitLogs = allHabitLogs,
                        todayAzkaar = todayAzkaar,
                        gardenItems = gardenItems,
                        currentStreak = currentStreak,
                        bestStreakRecorded = preferences.bestSalahStreak,
                        gardenTier = gardenTier,
                        showManageDeedsInitial = openManageDeedsCatalog,
                        onDismissManageDeedsInitial = { openManageDeedsCatalog = false },
                        onLogSalahForDay = { day, prayer, status ->
                            mihrabVm.logSalah(day, prayer, status)
                        },
                        onToggleHabit = { habitWithProgress ->
                            mihrabVm.toggleHabit(mihrabVm.todayEpochDay, habitWithProgress.habit)
                        },
                        onSetHabitEnabled = mihrabVm::setHabitEnabled,
                        onAddCustomHabit = mihrabVm::addCustomHabit,
                        onDeleteCustomHabit = mihrabVm::deleteCustomHabit,
                        onIncrementZikr = mihrabVm::incrementZikr,
                        onResetZikr = mihrabVm::resetZikr,
                        onAddCustomAzkaar = mihrabVm::addCustomAzkaar,
                        onToggleAzkaarFavorite = mihrabVm::toggleAzkaarFavorite,
                        onDeleteCustomAzkaar = mihrabVm::deleteCustomAzkaar,
                        modifier = Modifier.fillMaxSize()
                    )

                    MainDestination.BLOCKER -> BlockerScreen(
                        preferences = preferences,
                        installedApps = installedApps,
                        blockedApps = blockedApps,
                        onToggleBlockerEnabled = mihrabVm::setBlockerEnabled,
                        onSetLockMode = mihrabVm::setLockMode,
                        onSelectLockOverlayStyle = mihrabVm::setLockOverlayStyle,
                        onToggleLockedPrayer = mihrabVm::toggleLockedPrayer,
                        onSetRequireMat = mihrabVm::setRequireMatForHardLock,
                        onUploadPrayerMat = mihrabVm::savePrayerMatFromUri,
                        onClearPrayerMat = mihrabVm::clearPrayerMatReference,
                        onToggleAppBlocked = mihrabVm::toggleAppBlocked,
                        modifier = Modifier.fillMaxSize()
                    )

                    MainDestination.SETTINGS -> {
                        val todaySalahCount = remember(salahLogs, mihrabVm.todayEpochDay) {
                            salahLogs.count { log ->
                                log.dateEpochDay == mihrabVm.todayEpochDay &&
                                    runCatching { SalahStatus.valueOf(log.status).isCompleted }.getOrDefault(false)
                            }.coerceIn(0, 5)
                        }
                        val totalPrayersLogged = remember(salahLogs) {
                            salahLogs.count { log ->
                                runCatching { SalahStatus.valueOf(log.status).isCompleted }.getOrDefault(false)
                            }
                        }
                        val todayDeedsCount = remember(todayHabits) {
                            todayHabits.count { it.completed }
                        }
                        val zikrTodayCount = remember(todayAzkaar) {
                            todayAzkaar.sumOf { it.currentCount }
                        }
                        val localStatsSnapshot = remember(
                            preferences.circleDisplayName,
                            currentStreak,
                            preferences.bestSalahStreak,
                            todaySalahCount,
                            totalPrayersLogged,
                            todayDeedsCount,
                            zikrTodayCount,
                            gardenItems.size,
                            gardenTier,
                            mihrabVm.todayEpochDay
                        ) {
                            LocalWorshipStatsSnapshot(
                                displayName = preferences.circleDisplayName.ifBlank { "Member" },
                                salahStreak = currentStreak,
                                bestStreak = maxOf(currentStreak, preferences.bestSalahStreak),
                                todaySalahCount = todaySalahCount,
                                totalPrayersLogged = totalPrayersLogged,
                                todayDeedsCount = todayDeedsCount,
                                zikrTodayCount = zikrTodayCount,
                                gardenPlantCount = gardenItems.size,
                                gardenTierLabel = gardenTier.tierName,
                                syncedEpochDay = mihrabVm.todayEpochDay
                            )
                        }
                        SettingsScreen(
                            preferences = preferences,
                            pendingRestore = pendingRestore,
                            onSelectTheme = mihrabVm::setThemePreset,
                            onSetDarkModeOverride = mihrabVm::setDarkModeOverride,
                            onSetSurfaceFinishMode = mihrabVm::setSurfaceFinishMode,
                            onSetAccentOverride = mihrabVm::setAccentOverride,
                            onSetGradientIntensity = mihrabVm::setGradientIntensity,
                            onSetCardCornerRadiusDp = mihrabVm::setCardCornerRadiusDp,
                            onSelectUiFont = mihrabVm::setUiFont,
                            onSelectArabicFont = mihrabVm::setArabicFont,
                            onSetFontSizes = mihrabVm::setFontSizes,
                            onDetectLocation = mihrabVm::detectDeviceLocation,
                            onSetManualCity = mihrabVm::setManualLocation,
                            onSelectCalcMethod = mihrabVm::setCalculationMethod,
                            onSelectAsrMadhab = mihrabVm::setAsrMadhab,
                            onSetNotifications = mihrabVm::setNotifications,
                            onExportBackupUri = mihrabVm::exportBackup,
                            onPreviewImportUri = mihrabVm::previewRestoreBackup,
                            onConfirmRestore = mihrabVm::confirmRestoreBackup,
                            onDismissRestore = mihrabVm::dismissPendingRestore,
                            localStatsSnapshot = localStatsSnapshot,
                            onSaveCircleDisplayName = mihrabVm::setCircleDisplayName,
                            onShowMessage = mihrabVm::postStatusBanner,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                }
            }
        }
    }
}
