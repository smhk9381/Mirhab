package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.MihrabApplication
import com.example.data.local.UserPreferences
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.model.VerificationMethod
import com.example.data.model.WidgetThemeStyle
import com.example.prayer.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WidgetPalette(
    val background: ColorProvider,
    val surface: ColorProvider,
    val primaryText: ColorProvider,
    val secondaryText: ColorProvider,
    val accent: ColorProvider,
    val accentContent: ColorProvider,
    val badgeBg: ColorProvider,
    val badgeText: ColorProvider,
    val doneSurface: ColorProvider,
    val doneText: ColorProvider
)

object WidgetThemeHelper {
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val TAB_TODAY = "TODAY"
    const val TAB_QURAN = "QURAN"
    const val TAB_TRACKER = "TRACKER"
    const val TAB_ZIKR = "ZIKR"
    const val TAB_WIDGETS = "WIDGETS"

    fun paletteFor(styleName: String): WidgetPalette {
        val style = runCatching { WidgetThemeStyle.valueOf(styleName) }
            .getOrDefault(WidgetThemeStyle.SANCTUARY_EMERALD)

        return when (style) {
            WidgetThemeStyle.SANCTUARY_EMERALD -> WidgetPalette(
                background = ColorProvider(day = Color(0xFF0E4D34), night = Color(0xFF0A2E20)),
                surface = ColorProvider(day = Color(0xFF156143), night = Color(0xFF123F2D)),
                primaryText = ColorProvider(day = Color(0xFFFAF6EE), night = Color(0xFFF3EFE6)),
                secondaryText = ColorProvider(day = Color(0xFFCDE6D8), night = Color(0xFFA9CBB9)),
                accent = ColorProvider(day = Color(0xFFD9AA45), night = Color(0xFFE8C167)),
                accentContent = ColorProvider(day = Color(0xFF1E1604), night = Color(0xFF1E1604)),
                badgeBg = ColorProvider(day = Color(0xFF1C7351), night = Color(0xFF1B533C)),
                badgeText = ColorProvider(day = Color(0xFFFDF3D7), night = Color(0xFFFCE8B2)),
                doneSurface = ColorProvider(day = Color(0xFF23865F), night = Color(0xFF1F694B)),
                doneText = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFFE7FFF3))
            )

            WidgetThemeStyle.WARM_IVORY -> WidgetPalette(
                background = ColorProvider(day = Color(0xFFFAF5EA), night = Color(0xFF242019)),
                surface = ColorProvider(day = Color(0xFFF0E8D7), night = Color(0xFF312B21)),
                primaryText = ColorProvider(day = Color(0xFF143625), night = Color(0xFFF4EDE0)),
                secondaryText = ColorProvider(day = Color(0xFF53635A), night = Color(0xFFBDB3A3)),
                accent = ColorProvider(day = Color(0xFF0F5132), night = Color(0xFF7AD2A3)),
                accentContent = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF052E1B)),
                badgeBg = ColorProvider(day = Color(0xFFE5DAC2), night = Color(0xFF42392B)),
                badgeText = ColorProvider(day = Color(0xFF8A6213), night = Color(0xFFEAC773)),
                doneSurface = ColorProvider(day = Color(0xFFD5E9DC), night = Color(0xFF1B4532)),
                doneText = ColorProvider(day = Color(0xFF0B3C24), night = Color(0xFFB9F2D0))
            )

            WidgetThemeStyle.MIDNIGHT_GOLD -> WidgetPalette(
                background = ColorProvider(day = Color(0xFF101920), night = Color(0xFF0B1116)),
                surface = ColorProvider(day = Color(0xFF1B2934), night = Color(0xFF152028)),
                primaryText = ColorProvider(day = Color(0xFFF3F6F8), night = Color(0xFFF3F6F8)),
                secondaryText = ColorProvider(day = Color(0xFF9EB0BC), night = Color(0xFF9EB0BC)),
                accent = ColorProvider(day = Color(0xFFD9B24C), night = Color(0xFFE5C15E)),
                accentContent = ColorProvider(day = Color(0xFF211803), night = Color(0xFF211803)),
                badgeBg = ColorProvider(day = Color(0xFF283A47), night = Color(0xFF21303B)),
                badgeText = ColorProvider(day = Color(0xFFF7DB8E), night = Color(0xFFF7DB8E)),
                doneSurface = ColorProvider(day = Color(0xFF1B4B3A), night = Color(0xFF174032)),
                doneText = ColorProvider(day = Color(0xFFB9F0D3), night = Color(0xFFB9F0D3))
            )

            WidgetThemeStyle.DYNAMIC_SYSTEM -> WidgetPalette(
                background = ColorProvider(day = Color(0xFFEBF3ED), night = Color(0xFF18221D)),
                surface = ColorProvider(day = Color(0xFFDCEAE0), night = Color(0xFF24322B)),
                primaryText = ColorProvider(day = Color(0xFF11241B), night = Color(0xFFE9F2EC)),
                secondaryText = ColorProvider(day = Color(0xFF495E53), night = Color(0xFFA7BCB0)),
                accent = ColorProvider(day = Color(0xFF1B6B4A), night = Color(0xFF81D8AE)),
                accentContent = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF052E1B)),
                badgeBg = ColorProvider(day = Color(0xFFCDE1D4), night = Color(0xFF2F4238)),
                badgeText = ColorProvider(day = Color(0xFF104830), night = Color(0xFFBEEFD3)),
                doneSurface = ColorProvider(day = Color(0xFFC4E2CF), night = Color(0xFF1E4C38)),
                doneText = ColorProvider(day = Color(0xFF0A3923), night = Color(0xFFC0F4D7))
            )
        }
    }

    fun openTabAction(context: Context, tab: String): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_TAB, tab)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return actionStartActivity(intent)
    }

    fun openConfigAction(context: Context): Action {
        val intent = Intent(context, WidgetConfigActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return actionStartActivity(intent)
    }
}

object MihrabWidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        withContext(Dispatchers.IO) {
            runCatching { PrayerTimesWidget().updateAll(context) }
            runCatching { ZikrCounterWidget().updateAll(context) }
            runCatching { GardenStreakWidget().updateAll(context) }
            runCatching { DailyAyahDeedsWidget().updateAll(context) }
        }
    }
}

class ToggleSalahFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val prayerName = parameters[KEY_PRAYER] ?: return
        val prayer = runCatching { PrayerType.valueOf(prayerName) }.getOrNull() ?: return
        val app = context.applicationContext as? MihrabApplication ?: return
        val today = PrayerTimeCalculator.epochDayFor()
        val existing = app.container.database.salahLogDao().getLog(today, prayer.name)
        val currentlyCompleted = existing?.status?.let {
            runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false)
        } ?: false
        val nextStatus = if (currentlyCompleted) SalahStatus.PENDING else SalahStatus.ON_TIME
        app.container.salahRepository.markSalahCompleted(
            epochDay = today,
            prayer = prayer,
            status = nextStatus,
            verificationMethod = VerificationMethod.TAP
        )
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        if (nextStatus.isCompleted && prefs.activeLockPrayer == prayer.name && prefs.activeLockDateEpochDay == today) {
            app.container.preferencesRepository.setActiveLock(null, 0L)
            com.example.blocker.AppLockForegroundService.stop(context)
        }
        MihrabWidgetUpdater.updateAllWidgets(context)
    }

    companion object {
        val KEY_PRAYER = ActionParameters.Key<String>("prayer_type")
    }
}

class IncrementZikrWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val delta = parameters[KEY_DELTA] ?: 1
        val app = context.applicationContext as? MihrabApplication ?: return
        app.container.salahRepository.ensureSeeded()
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val allAzkaar = app.container.database.azkaarDao().getAllAzkaarOnce()
        val selected = allAzkaar.firstOrNull { it.id == prefs.selectedWidgetZikrId }
            ?: allAzkaar.firstOrNull { it.isFavorite }
            ?: allAzkaar.firstOrNull()
            ?: return
        app.container.salahRepository.incrementZikr(
            epochDay = PrayerTimeCalculator.epochDayFor(),
            azkaar = selected,
            delta = delta
        )
        MihrabWidgetUpdater.updateAllWidgets(context)
    }

    companion object {
        val KEY_DELTA = ActionParameters.Key<Int>("zikr_delta")
    }
}

class ResetZikrWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? MihrabApplication ?: return
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val allAzkaar = app.container.database.azkaarDao().getAllAzkaarOnce()
        val selected = allAzkaar.firstOrNull { it.id == prefs.selectedWidgetZikrId }
            ?: allAzkaar.firstOrNull { it.isFavorite }
            ?: allAzkaar.firstOrNull()
            ?: return
        app.container.salahRepository.resetZikrForDay(
            epochDay = PrayerTimeCalculator.epochDayFor(),
            azkaar = selected
        )
        MihrabWidgetUpdater.updateAllWidgets(context)
    }
}

class CycleWidgetZikrAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? MihrabApplication ?: return
        app.container.salahRepository.ensureSeeded()
        val allAzkaar = app.container.database.azkaarDao().getAllAzkaarOnce()
            .sortedWith(compareByDescending<com.example.data.local.AzkaarEntity> { it.isFavorite }.thenBy { it.id })
        if (allAzkaar.isEmpty()) return
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val currentIdx = allAzkaar.indexOfFirst { it.id == prefs.selectedWidgetZikrId }
        val next = allAzkaar[(currentIdx + 1) % allAzkaar.size]
        app.container.preferencesRepository.setSelectedWidgetZikrId(next.id)
        MihrabWidgetUpdater.updateAllWidgets(context)
    }
}

class ToggleHabitFromWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val habitId = parameters[KEY_HABIT_ID] ?: return
        val app = context.applicationContext as? MihrabApplication ?: return
        val habit = app.container.database.habitDao().getAllHabitsOnce().firstOrNull { it.id == habitId }
            ?: return
        app.container.salahRepository.toggleHabitCompletion(PrayerTimeCalculator.epochDayFor(), habit)
        MihrabWidgetUpdater.updateAllWidgets(context)
    }

    companion object {
        val KEY_HABIT_ID = ActionParameters.Key<Long>("habit_id")
    }
}

class CycleDailyAyahWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? MihrabApplication ?: return
        app.container.preferencesRepository.advanceWidgetDailyAyah(DailyAyahCatalog.curatedReferences.size)
        DailyAyahDeedsWidget().updateAll(context)
    }
}

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        MihrabWidgetUpdater.updateAllWidgets(context)
    }
}
