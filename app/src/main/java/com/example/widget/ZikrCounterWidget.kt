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
import com.example.data.local.AzkaarEntity
import com.example.data.local.UserPreferences
import com.example.prayer.PrayerTimeCalculator

class ZikrCounterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ZikrCounterWidget()
}

class ZikrCounterWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MihrabApplication
        app.container.salahRepository.ensureSeeded()
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val azkaarList = app.container.database.azkaarDao().getAllAzkaarOnce()
        val selected = azkaarList.firstOrNull { it.id == prefs.selectedWidgetZikrId }
            ?: azkaarList.firstOrNull { it.isFavorite }
            ?: azkaarList.firstOrNull()
        val today = PrayerTimeCalculator.epochDayFor()
        val log = selected?.let { app.container.database.azkaarDao().getZikrLog(today, it.id) }
        val currentCount = log?.currentCount ?: 0
        val targetCount = log?.targetCount ?: (selected?.dailyTarget ?: 33)

        provideContent {
            ZikrCounterWidgetContent(
                context = context,
                prefs = prefs,
                azkaar = selected,
                currentCount = currentCount,
                targetCount = targetCount
            )
        }
    }

    companion object {
        private val RESPONSIVE_SIZES = setOf(
            DpSize(130.dp, 110.dp),
            DpSize(220.dp, 120.dp),
            DpSize(240.dp, 210.dp)
        )
    }
}

@Composable
private fun ZikrCounterWidgetContent(
    context: Context,
    prefs: UserPreferences,
    azkaar: AzkaarEntity?,
    currentCount: Int,
    targetCount: Int
) {
    val size = LocalSize.current
    val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeStyle)
    val completed = targetCount > 0 && currentCount >= targetCount
    val pct = if (targetCount > 0) ((currentCount * 100) / targetCount).coerceIn(0, 100) else 0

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
            .clickable(WidgetThemeHelper.openTabAction(context, WidgetThemeHelper.TAB_ZIKR))
            .padding(12.dp)
    ) {
        // Header: Selected Zikr title + Next switcher
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = azkaar?.title ?: "SubhanAllah",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            Box(
                modifier = GlanceModifier
                    .cornerRadius(8.dp)
                    .background(palette.badgeBg)
                    .clickable(actionRunCallback<CycleWidgetZikrAction>())
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Next ↻",
                    style = TextStyle(
                        color = palette.badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (size.width >= 200.dp && azkaar != null) {
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = azkaar.arabicText,
                style = TextStyle(
                    color = palette.accent,
                    fontSize = if (size.height >= 180.dp) 18.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                ),
                modifier = GlanceModifier.fillMaxWidth(),
                maxLines = if (size.height >= 180.dp) 2 else 1
            )
            if (prefs.widgetShowZikrTransliteration && size.height >= 180.dp && azkaar.transliteration.isNotBlank()) {
                Text(
                    text = azkaar.transliteration,
                    style = TextStyle(color = palette.secondaryText, fontSize = 11.sp),
                    maxLines = 2
                )
            }
        }

        // Center counter display
        Column(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$currentCount / $targetCount",
                style = TextStyle(
                    color = if (completed) palette.accent else palette.primaryText,
                    fontSize = if (size.width >= 200.dp) 24.sp else 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = if (completed) "Goal complete • +1 Flower" else "$pct% of daily goal",
                style = TextStyle(
                    color = if (completed) palette.accent else palette.secondaryText,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }

        // Action bar
        if (size.width < 200.dp) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(if (completed) palette.doneSurface else palette.accent)
                    .clickable(
                        actionRunCallback<IncrementZikrWidgetAction>(
                            actionParametersOf(IncrementZikrWidgetAction.KEY_DELTA to 1)
                        )
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+1 Tap",
                    style = TextStyle(
                        color = if (completed) palette.doneText else palette.accentContent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        } else {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(palette.surface)
                        .clickable(actionRunCallback<ResetZikrWidgetAction>())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset",
                        style = TextStyle(color = palette.secondaryText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    )
                }
                Spacer(GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(palette.surface)
                        .clickable(
                            actionRunCallback<IncrementZikrWidgetAction>(
                                actionParametersOf(IncrementZikrWidgetAction.KEY_DELTA to 10)
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+10",
                        style = TextStyle(color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .cornerRadius(12.dp)
                        .background(if (completed) palette.doneSurface else palette.accent)
                        .clickable(
                            actionRunCallback<IncrementZikrWidgetAction>(
                                actionParametersOf(IncrementZikrWidgetAction.KEY_DELTA to 1)
                            )
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+1 Tasbih",
                        style = TextStyle(
                            color = if (completed) palette.doneText else palette.accentContent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
