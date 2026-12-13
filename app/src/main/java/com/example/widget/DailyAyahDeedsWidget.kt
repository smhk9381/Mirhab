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
import com.example.data.local.UserPreferences
import com.example.data.repo.HabitWithProgress
import com.example.prayer.PrayerTimeCalculator

object DailyAyahCatalog {
    data class CuratedAyah(
        val surah: Int,
        val ayah: Int,
        val englishFallback: String
    )

    val curatedReferences = listOf(
        CuratedAyah(94, 5, "For indeed, with hardship comes ease."),
        CuratedAyah(13, 28, "Unquestionably, by the remembrance of Allah hearts are assured."),
        CuratedAyah(2, 286, "Allah does not charge a soul except within its capacity."),
        CuratedAyah(2, 152, "So remember Me; I will remember you. And be grateful to Me."),
        CuratedAyah(3, 139, "So do not weaken and do not grieve, and you will be superior if you are believers."),
        CuratedAyah(65, 3, "And whoever relies upon Allah — then He is sufficient for him."),
        CuratedAyah(39, 53, "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins."),
        CuratedAyah(29, 69, "Those who strive for Us — We will surely guide them to Our ways.")
    )
}

class DailyAyahDeedsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyAyahDeedsWidget()
}

class DailyAyahDeedsWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(RESPONSIVE_SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as MihrabApplication
        app.container.salahRepository.ensureSeeded()
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val today = PrayerTimeCalculator.epochDayFor()

        val idx = (prefs.widgetDailyAyahIndex + (today % DailyAyahCatalog.curatedReferences.size).toInt()) %
            DailyAyahCatalog.curatedReferences.size
        val ref = DailyAyahCatalog.curatedReferences[idx]
        val surah = app.container.quranRepository.getSurah(ref.surah)
        val ayahArabic = surah?.ayahs?.getOrNull(ref.ayah - 1)?.arabicText
            ?: "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا"
        val surahLabel = "${surah?.englishName ?: "Quran"} ${ref.surah}:${ref.ayah}"

        val enabledHabits = app.container.database.habitDao().getAllHabitsOnce()
            .filter { it.isEnabled }
            .take(4)
        val habitLogs = app.container.database.habitDao().getAllHabitLogsOnce()
            .filter { it.dateEpochDay == today }
            .associateBy { it.habitId }
        val deeds = enabledHabits.map { h ->
            val log = habitLogs[h.id]
            HabitWithProgress(
                habit = h,
                progressCount = log?.progressCount ?: 0,
                completed = log?.completed ?: false
            )
        }

        provideContent {
            DailyAyahDeedsWidgetContent(
                context = context,
                prefs = prefs,
                surahLabel = surahLabel,
                ayahArabic = ayahArabic,
                ayahTranslation = ref.englishFallback,
                deeds = deeds
            )
        }
    }

    companion object {
        private val RESPONSIVE_SIZES = setOf(
            DpSize(200.dp, 120.dp),
            DpSize(260.dp, 200.dp),
            DpSize(320.dp, 260.dp)
        )
    }
}

@Composable
private fun DailyAyahDeedsWidgetContent(
    context: Context,
    prefs: UserPreferences,
    surahLabel: String,
    ayahArabic: String,
    ayahTranslation: String,
    deeds: List<HabitWithProgress>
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
            .clickable(WidgetThemeHelper.openTabAction(context, WidgetThemeHelper.TAB_QURAN))
            .padding(12.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ayah • $surahLabel",
                style = TextStyle(
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            Box(
                modifier = GlanceModifier
                    .cornerRadius(8.dp)
                    .background(palette.badgeBg)
                    .clickable(actionRunCallback<CycleDailyAyahWidgetAction>())
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Next ↻",
                    style = TextStyle(color = palette.badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = ayahArabic,
            style = TextStyle(
                color = palette.primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            ),
            modifier = GlanceModifier.fillMaxWidth(),
            maxLines = 2
        )
        Text(
            text = "\"$ayahTranslation\"",
            style = TextStyle(color = palette.secondaryText, fontSize = 11.sp),
            maxLines = 2
        )

        if (size.height >= 180.dp && deeds.isNotEmpty()) {
            Spacer(GlanceModifier.height(8.dp))
            Text(
                text = "Today's Good Deeds",
                style = TextStyle(color = palette.secondaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.height(4.dp))
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                deeds.take(3).forEach { deed ->
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .cornerRadius(10.dp)
                            .background(if (deed.completed) palette.doneSurface else palette.surface)
                            .clickable(
                                actionRunCallback<ToggleHabitFromWidgetAction>(
                                    actionParametersOf(ToggleHabitFromWidgetAction.KEY_HABIT_ID to deed.habit.id)
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (deed.completed) "✓" else "○",
                            style = TextStyle(
                                color = if (deed.completed) palette.doneText else palette.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.width(6.dp))
                        Text(
                            text = deed.habit.title,
                            style = TextStyle(
                                color = if (deed.completed) palette.doneText else palette.primaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
