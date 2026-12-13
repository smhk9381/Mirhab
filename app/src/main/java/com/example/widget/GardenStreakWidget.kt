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
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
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
import androidx.glance.text.TextStyle
import com.example.MihrabApplication
import com.example.data.local.UserPreferences
import com.example.data.model.GardenSourceType
import com.example.data.model.GardenTier
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerTimeCalculator

class GardenStreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GardenStreakWidget()
}

class GardenStreakWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MihrabApplication
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val allLogs = app.container.database.salahLogDao().getAllLogsOnce()
        val streak = SalahRepository.computeCurrentSalahStreak(allLogs)
        val today = PrayerTimeCalculator.epochDayFor()
        val todayPrayerStatus = allLogs.filter { it.dateEpochDay == today }.associate { it.prayerType to it.status }
        val gardenItems = app.container.database.gardenDao().getAllGardenItemsOnce()
        val treeCount = gardenItems.count { it.sourceType == GardenSourceType.SALAH.name }
        val flowerCount = gardenItems.size - treeCount
        val tier = GardenTier.forStreak(maxOf(streak, prefs.bestSalahStreak))
        val enabledHabits = app.container.database.habitDao().getAllHabitsOnce().filter { it.isEnabled }
        val doneHabits = app.container.database.habitDao().getAllHabitLogsOnce()
            .count { it.dateEpochDay == today && it.completed }

        provideContent {
            GardenStreakWidgetContent(
                context = context,
                prefs = prefs,
                streak = streak,
                tier = tier,
                treeCount = treeCount,
                flowerCount = flowerCount,
                todayPrayerStatus = todayPrayerStatus,
                doneHabits = doneHabits,
                totalHabits = enabledHabits.size
            )
        }
    }

    companion object {
        private val RESPONSIVE_SIZES = setOf(
            DpSize(130.dp, 110.dp),
            DpSize(240.dp, 120.dp),
            DpSize(260.dp, 200.dp)
        )
    }
}

@Composable
private fun GardenStreakWidgetContent(
    context: Context,
    prefs: UserPreferences,
    streak: Int,
    tier: GardenTier,
    treeCount: Int,
    flowerCount: Int,
    todayPrayerStatus: Map<String, String>,
    doneHabits: Int,
    totalHabits: Int
) {
    val size = LocalSize.current
    val palette = WidgetThemeHelper.paletteFor(prefs.widgetThemeStyle)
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
            .clickable(WidgetThemeHelper.openTabAction(context, WidgetThemeHelper.TAB_TRACKER))
            .padding(12.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Sanctuary Garden",
                    style = TextStyle(color = palette.secondaryText, fontSize = 11.sp),
                    maxLines = 1
                )
                Text(
                    text = tier.tierName,
                    style = TextStyle(
                        color = palette.primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
            Box(
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(palette.badgeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$streak Streak",
                    style = TextStyle(
                        color = palette.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .cornerRadius(12.dp)
                    .background(palette.surface)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$treeCount",
                    style = TextStyle(color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Trees",
                    style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                )
            }
            Spacer(GlanceModifier.width(6.dp))
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .cornerRadius(12.dp)
                    .background(palette.surface)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$flowerCount",
                    style = TextStyle(color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Flowers",
                    style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                )
            }
            if (size.width >= 220.dp) {
                Spacer(GlanceModifier.width(6.dp))
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .cornerRadius(12.dp)
                        .background(palette.surface)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$doneHabits/$totalHabits",
                        style = TextStyle(color = palette.primaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Deeds",
                        style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                    )
                }
            }
        }

        if (size.height >= 170.dp || size.width >= 220.dp) {
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrayerType.ordered.forEachIndexed { idx, p ->
                    val done = todayPrayerStatus[p.name]?.let {
                        runCatching { SalahStatus.valueOf(it).isCompleted }.getOrDefault(false)
                    } == true
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .cornerRadius(8.dp)
                            .background(if (done) palette.doneSurface else palette.surface)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (done) "✓ ${p.displayName.take(1)}" else p.displayName.take(1),
                            style = TextStyle(
                                color = if (done) palette.doneText else palette.secondaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (idx < PrayerType.ordered.lastIndex) {
                        Spacer(GlanceModifier.width(4.dp))
                    }
                }
            }
        }
    }
}
