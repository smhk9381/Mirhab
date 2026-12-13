package com.example.widget

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.MihrabApplication
import com.example.data.local.SalahLogEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerTimesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerTimesWidget()
}

class PrayerTimesWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MihrabApplication
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val cal = Calendar.getInstance()
        val method = runCatching { CalculationMethod.valueOf(prefs.calculationMethod) }
            .getOrDefault(CalculationMethod.MWL)
        val madhab = runCatching { AsrMadhab.valueOf(prefs.asrMadhab) }
            .getOrDefault(AsrMadhab.SHAFI)
        val prayerTimes = PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            method = method,
            madhab = madhab
        )
        val allLogs = app.container.database.salahLogDao().getAllLogsOnce()
        val todayLogs = allLogs.filter { it.dateEpochDay == prayerTimes.dateEpochDay }
            .associateBy { it.prayerType }
        val streak = SalahRepository.computeCurrentSalahStreak(allLogs)

        provideContent {
            PrayerTimesWidgetContent(
                context = context,
                prefs = prefs,
                prayerTimes = prayerTimes,
                todayLogs = todayLogs,
                streak = streak
            )
        }
    }

    companion object {
        private val RESPONSIVE_SIZES = setOf(
            DpSize(140.dp, 110.dp),
            DpSize(240.dp, 120.dp),
            DpSize(260.dp, 210.dp),
            DpSize(320.dp, 260.dp)
        )
    }
}

@Composable
private fun PrayerTimesWidgetContent(
    context: Context,
    prefs: UserPreferences,
    prayerTimes: DailyPrayerTimes,
    todayLogs: Map<String, SalahLogEntity>,
    streak: Int
) {
    val size = LocalSize.current
    val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeStyle)
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val compactTimeFmt = SimpleDateFormat("h:mm", Locale.getDefault())
    val now = System.currentTimeMillis()
    val nextPrayer = PrayerType.ordered.firstOrNull { prayerTimes.timeFor(it) > now } ?: PrayerType.FAJR
    val nextTime = if (prayerTimes.timeFor(nextPrayer) > now) {
        prayerTimes.timeFor(nextPrayer)
    } else {
        prayerTimes.fajrMillis + 86_400_000L
    }
    val completedCount = PrayerType.ordered.count { p ->
        todayLogs[p.name]?.status?.let { runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false) } == true
    }

    val radiusMod = if (Build.VERSION.SDK_INT >= 31) {
        GlanceModifier.cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        GlanceModifier.cornerRadius(20.dp)
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .then(radiusMod)
            .background(palette.background)
            .clickable(WidgetThemeHelper.openTabAction(context, WidgetThemeHelper.TAB_TODAY))
            .padding(12.dp)
    ) {
        // Header row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = if (size.width >= 220.dp) prefs.cityName else "Next • ${nextPrayer.displayName}",
                    style = TextStyle(
                        color = palette.secondaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
                if (prefs.widgetShowHijriDate && size.width >= 220.dp) {
                    Text(
                        text = prayerTimes.hijriDateFormatted,
                        style = TextStyle(color = palette.secondaryText, fontSize = 10.sp),
                        maxLines = 1
                    )
                }
            }
            if (prefs.widgetShowStreakBadge) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(palette.badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$streak★  $completedCount/5",
                        style = TextStyle(
                            color = palette.badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(GlanceModifier.height(6.dp))

        when {
            // Compact 2x2 mode
            size.width < 220.dp && size.height < 185.dp -> {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (prefs.widgetShowArabicNames) {
                            "${nextPrayer.displayName}  ${nextPrayer.arabicName}"
                        } else {
                            nextPrayer.displayName
                        },
                        style = TextStyle(
                            color = palette.primaryText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = timeFmt.format(Date(nextTime)),
                        style = TextStyle(
                            color = palette.accent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                val isDone = todayLogs[nextPrayer.name]?.status?.let {
                    runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false)
                } == true
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(12.dp)
                        .background(if (isDone) palette.doneSurface else palette.accent)
                        .clickable(
                            actionRunCallback<ToggleSalahFromWidgetAction>(
                                actionParametersOf(ToggleSalahFromWidgetAction.KEY_PRAYER to nextPrayer.name)
                            )
                        )
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDone) "✓ Prayed" else "I Prayed",
                        style = TextStyle(
                            color = if (isDone) palette.doneText else palette.accentContent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Wide 4x2 mode: Next banner + all 5 prayer columns
            size.height < 185.dp -> {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Next: ${nextPrayer.displayName} ${timeFmt.format(Date(nextTime))}",
                        style = TextStyle(
                            color = palette.primaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = GlanceModifier.defaultWeight(),
                        maxLines = 1
                    )
                    Text(
                        text = "Customize ⚙",
                        style = TextStyle(color = palette.secondaryText, fontSize = 11.sp),
                        modifier = GlanceModifier.clickable(WidgetThemeHelper.openConfigAction(context))
                    )
                }
                Spacer(GlanceModifier.height(8.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrayerType.ordered.forEachIndexed { idx, prayer ->
                        val isDone = todayLogs[prayer.name]?.status?.let {
                            runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false)
                        } == true
                        val isNext = prayer == nextPrayer
                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .cornerRadius(12.dp)
                                .background(
                                    when {
                                        isDone -> palette.doneSurface
                                        isNext -> palette.accent
                                        else -> palette.surface
                                    }
                                )
                                .clickable(
                                    actionRunCallback<ToggleSalahFromWidgetAction>(
                                        actionParametersOf(ToggleSalahFromWidgetAction.KEY_PRAYER to prayer.name)
                                    )
                                )
                                .padding(vertical = 7.dp, horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isDone) "✓ ${prayer.displayName.take(3)}" else prayer.displayName.take(3),
                                style = TextStyle(
                                    color = when {
                                        isDone -> palette.doneText
                                        isNext -> palette.accentContent
                                        else -> palette.primaryText
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = compactTimeFmt.format(Date(prayerTimes.timeFor(prayer))),
                                style = TextStyle(
                                    color = when {
                                        isDone -> palette.doneText
                                        isNext -> palette.accentContent
                                        else -> palette.secondaryText
                                    },
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1
                            )
                        }
                        if (idx < PrayerType.ordered.lastIndex) {
                            Spacer(GlanceModifier.width(4.dp))
                        }
                    }
                }
            }

            // Expanded / Tall 4x3+ mode: All 5 interactive prayer rows + Sunrise
            else -> {
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight()
                ) {
                    PrayerType.ordered.forEach { prayer ->
                        val isDone = todayLogs[prayer.name]?.status?.let {
                            runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false)
                        } == true
                        val isNext = prayer == nextPrayer
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .cornerRadius(12.dp)
                                .background(
                                    when {
                                        isDone -> palette.doneSurface
                                        isNext -> palette.surface
                                        else -> palette.surface
                                    }
                                )
                                .clickable(
                                    actionRunCallback<ToggleSalahFromWidgetAction>(
                                        actionParametersOf(ToggleSalahFromWidgetAction.KEY_PRAYER to prayer.name)
                                    )
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (prefs.widgetShowArabicNames) {
                                    "${prayer.displayName}  ${prayer.arabicName}"
                                } else {
                                    prayer.displayName
                                },
                                style = TextStyle(
                                    color = if (isDone) palette.doneText else palette.primaryText,
                                    fontSize = 13.sp,
                                    fontWeight = if (isNext || isDone) FontWeight.Bold else FontWeight.Medium
                                ),
                                modifier = GlanceModifier.defaultWeight(),
                                maxLines = 1
                            )
                            Text(
                                text = timeFmt.format(Date(prayerTimes.timeFor(prayer))),
                                style = TextStyle(
                                    color = if (isDone) palette.doneText else palette.secondaryText,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(GlanceModifier.width(8.dp))
                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(8.dp)
                                    .background(if (isDone) palette.accent else palette.badgeBg)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isDone) "✓" else if (isNext) "Next" else "Log",
                                    style = TextStyle(
                                        color = if (isDone) palette.accentContent else palette.badgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(GlanceModifier.height(4.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sunrise ${timeFmt.format(Date(prayerTimes.sunriseMillis))}",
                        style = TextStyle(color = palette.secondaryText, fontSize = 11.sp),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = "Customize",
                        style = TextStyle(
                            color = palette.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = GlanceModifier.clickable(WidgetThemeHelper.openConfigAction(context))
                    )
                }
            }
        }
    }
}
