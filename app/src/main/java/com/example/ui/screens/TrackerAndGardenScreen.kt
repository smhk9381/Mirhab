package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AzkaarEntity
import com.example.data.local.GardenItemEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.SalahLogEntity
import com.example.data.model.GardenSpecies
import com.example.data.model.GardenTier
import com.example.data.model.HabitCategory
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.repo.AzkaarWithProgress
import com.example.data.repo.HabitWithProgress
import com.example.data.repo.SalahRepository
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.components.DigitalGardenCanvas
import com.example.ui.theme.LocalArabicFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TrackerSubTab(val label: String) {
    GARDEN_STATS("Garden & Stats"),
    GOOD_DEEDS("Good Deeds"),
    ZIKR_COUNTER("Zikr Counter")
}

private enum class GraphPeriod(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    ANNUAL("Annual")
}

private data class MonthChunk(
    val year: Int,
    val monthZeroBased: Int,
    val title: String,
    val daysCount: Int,
    val firstDayOffset: Int,
    val firstEpochDay: Long
)

private data class GraphBarPoint(
    val label: String,
    val onTimeRatio: Float,
    val lateRatio: Float,
    val totalRatio: Float
)

@Composable
fun TrackerAndGardenScreen(
    selectedSubTab: TrackerSubTab,
    onSelectSubTab: (TrackerSubTab) -> Unit,
    todayEpochDay: Long,
    salahLogs: List<SalahLogEntity>,
    allHabits: List<HabitEntity>,
    todayHabits: List<HabitWithProgress>,
    allHabitLogs: List<HabitLogEntity>,
    todayAzkaar: List<AzkaarWithProgress>,
    gardenItems: List<GardenItemEntity>,
    currentStreak: Int,
    bestStreakRecorded: Int,
    gardenTier: GardenTier,
    showManageDeedsInitial: Boolean,
    onDismissManageDeedsInitial: () -> Unit,
    onLogSalahForDay: (Long, PrayerType, SalahStatus) -> Unit,
    onToggleHabit: (HabitWithProgress) -> Unit,
    onSetHabitEnabled: (Long, Boolean) -> Unit,
    onAddCustomHabit: (String, String, HabitCategory, Int, String) -> Unit,
    onDeleteCustomHabit: (Long) -> Unit,
    onIncrementZikr: (AzkaarEntity, Int) -> Unit,
    onResetZikr: (AzkaarEntity) -> Unit,
    onAddCustomAzkaar: (String, String, String, String, Int) -> Unit,
    onToggleAzkaarFavorite: (AzkaarEntity) -> Unit,
    onDeleteCustomAzkaar: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedSubTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            TrackerSubTab.entries.forEach { tab ->
                Tab(
                    selected = selectedSubTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = { Text(tab.label, maxLines = 1) },
                    modifier = Modifier.testTag("tracker_tab_${tab.name.lowercase()}")
                )
            }
        }

        AnimatedContent(
            targetState = selectedSubTab,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "trackerTabTransition",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                TrackerSubTab.GARDEN_STATS -> GardenAndStatsOverview(
                    todayEpochDay = todayEpochDay,
                    salahLogs = salahLogs,
                    gardenItems = gardenItems,
                    currentStreak = currentStreak,
                    bestStreak = maxOf(bestStreakRecorded, SalahRepository.computeBestSalahStreak(salahLogs)),
                    gardenTier = gardenTier,
                    onLogSalahForDay = onLogSalahForDay
                )
                TrackerSubTab.GOOD_DEEDS -> GoodDeedsView(
                    allHabits = allHabits,
                    todayHabits = todayHabits,
                    allHabitLogs = allHabitLogs,
                    openCatalogOnStart = showManageDeedsInitial,
                    onDismissCatalogStart = onDismissManageDeedsInitial,
                    onToggleHabit = onToggleHabit,
                    onSetHabitEnabled = onSetHabitEnabled,
                    onAddCustomHabit = onAddCustomHabit,
                    onDeleteCustomHabit = onDeleteCustomHabit
                )
                TrackerSubTab.ZIKR_COUNTER -> ZikrCounterView(
                    azkaarList = todayAzkaar,
                    onIncrement = onIncrementZikr,
                    onReset = onResetZikr,
                    onAddCustomAzkaar = onAddCustomAzkaar,
                    onToggleFavorite = onToggleAzkaarFavorite,
                    onDeleteCustom = onDeleteCustomAzkaar
                )
            }
        }
    }
}

@Composable
private fun GardenAndStatsOverview(
    todayEpochDay: Long,
    salahLogs: List<SalahLogEntity>,
    gardenItems: List<GardenItemEntity>,
    currentStreak: Int,
    bestStreak: Int,
    gardenTier: GardenTier,
    onLogSalahForDay: (Long, PrayerType, SalahStatus) -> Unit
) {
    val logsByDay = remember(salahLogs) { salahLogs.groupBy { it.dateEpochDay } }
    var editingEpochDay by remember { mutableStateOf<Long?>(null) }
    var graphPeriod by remember { mutableStateOf(GraphPeriod.WEEKLY) }
    var showGardenLedger by remember { mutableStateOf(false) }

    val treesCount = remember(gardenItems) {
        gardenItems.count { runCatching { GardenSpecies.valueOf(it.species) }.getOrNull()?.isTree == true }
    }
    val flowersCount = gardenItems.size - treesCount
    val nextTier = remember(gardenTier) {
        GardenTier.entries.getOrNull(gardenTier.ordinal + 1)
    }

    val animatedStreak by animateIntAsState(
        targetValue = currentStreak,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
        label = "overviewStreak"
    )
    val animatedTrees by animateIntAsState(
        targetValue = treesCount,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
        label = "overviewTrees"
    )
    val animatedFlowers by animateIntAsState(
        targetValue = flowersCount,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f),
        label = "overviewFlowers"
    )

    val monthChunks = remember(todayEpochDay) { buildRecentMonthChunks(6) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. TOP: Living Digital Sanctuary Garden
        item(key = "garden_section") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tracker_digital_garden_card"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = gardenTier.tierName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = gardenTier.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Whatshot,
                                    contentDescription = "Salah Streak",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("$animatedStreak", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    DigitalGardenCanvas(
                        items = gardenItems,
                        tier = gardenTier,
                        height = 250.dp,
                        interactive = true
                    )

                    if (nextTier != null) {
                        val effectiveStreak = maxOf(currentStreak, bestStreak)
                        val progress = (effectiveStreak.toFloat() / nextTier.minStreak.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Next expansion: ${nextTier.tierName} at ${nextTier.minStreak} Salah streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricStatCard(
                            title = "Trees (Salah)",
                            value = "$animatedTrees",
                            subtitle = "1 tree / prayer",
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            title = "Flowers (Deeds)",
                            value = "$animatedFlowers",
                            subtitle = "1 flower / deed",
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            title = "Best Streak",
                            value = "$bestStreak",
                            subtitle = "+1 / prayer",
                            modifier = Modifier.weight(1f),
                            highlight = true
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showGardenLedger = !showGardenLedger }
                            .padding(vertical = 4.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (gardenItems.isEmpty()) {
                                "Log a Salah or Good Deed to plant your first seed"
                            } else {
                                "Recent Sanctuary Growth (${gardenItems.size})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (showGardenLedger) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle recent plants",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = showGardenLedger && gardenItems.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            gardenItems.asReversed().take(8).forEach { plant ->
                                val species = runCatching { GardenSpecies.valueOf(plant.species) }
                                    .getOrDefault(GardenSpecies.OLIVE_TREE)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (species.isTree) Icons.Rounded.Park else Icons.Rounded.LocalFlorist,
                                        contentDescription = null,
                                        tint = if (species.isTree) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${species.label} • ${plant.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. SECOND: Monthly Chunks Heatmap (Every prayer is 1 dot -> 5 dots a day)
        item(key = "monthly_heatmap_section") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monthly_5dot_heatmap_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Monthly Prayer Heatmap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "5 dots per day (Fajr, Dhuhr, Asr, Maghrib, Isha). Tap any day to edit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(monthChunks, key = { "${it.year}_${it.monthZeroBased}" }) { chunk ->
                            MonthlyFiveDotChunkCard(
                                chunk = chunk,
                                todayEpochDay = todayEpochDay,
                                logsByDay = logsByDay,
                                onDayClick = { day -> editingEpochDay = day }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotLegendItem(color = MaterialTheme.colorScheme.primary, label = "On Time")
                        DotLegendItem(color = MaterialTheme.colorScheme.tertiary, label = "Late")
                        DotLegendItem(color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f), label = "Missed")
                        DotLegendItem(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), label = "Pending")
                    }
                }
            }
        }

        // 3. THIRD: Weekly, Monthly & Annual Graph
        item(key = "analytics_graph_section") {
            val graphPoints = remember(graphPeriod, todayEpochDay, logsByDay) {
                buildGraphSeries(graphPeriod, todayEpochDay, logsByDay)
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("salah_multi_period_graph_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Salah Consistency Graph",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GraphPeriod.entries.forEach { period ->
                            FilterChip(
                                selected = graphPeriod == period,
                                onClick = { graphPeriod = period },
                                label = { Text(period.label) },
                                modifier = Modifier.testTag("graph_period_${period.name.lowercase()}")
                            )
                        }
                    }

                    AnimatedSalahBarAndLineGraph(
                        points = graphPoints,
                        period = graphPeriod
                    )
                }
            }
        }

        // 4. Prayer-by-Prayer Consistency
        item(key = "per_prayer_consistency") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "30-Day Prayer Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val windowDays = 30
                    PrayerType.ordered.forEach { prayer ->
                        val count = remember(logsByDay, todayEpochDay, prayer) {
                            (0 until windowDays).count { offset ->
                                val dayLogs = logsByDay[todayEpochDay - offset].orEmpty()
                                val st = dayLogs.firstOrNull { it.prayerType == prayer.name }?.status
                                st == SalahStatus.ON_TIME.name || st == SalahStatus.LATE.name
                            }
                        }
                        val ratio = count / windowDays.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(prayer.displayName, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "$count / $windowDays days (${(ratio * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                    }
                }
            }
        }

        // 5. Recent History (7 days quick-edit)
        item(key = "recent_history_header") {
            Text(
                text = "Recent Salah History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        val recentDays = (0L until 7L).map { todayEpochDay - it }
        items(recentDays, key = { "hist_$it" }) { day ->
            val dayLogs = logsByDay[day].orEmpty().associateBy { it.prayerType }
            val completed = PrayerType.ordered.count { p ->
                val st = dayLogs[p.name]?.status
                st == SalahStatus.ON_TIME.name || st == SalahStatus.LATE.name
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { editingEpochDay = day }
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = formatEpochDayLabel(day, todayEpochDay),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$completed of 5 prayers completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        PrayerType.ordered.forEach { p ->
                            val st = dayLogs[p.name]?.status?.let {
                                runCatching { SalahStatus.valueOf(it) }.getOrNull()
                            } ?: SalahStatus.PENDING
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (st) {
                                            SalahStatus.ON_TIME -> MaterialTheme.colorScheme.primary
                                            SalahStatus.LATE -> MaterialTheme.colorScheme.tertiary
                                            SalahStatus.MISSED -> MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                                            SalahStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }

    if (editingEpochDay != null) {
        val day = editingEpochDay!!
        val dayLogs = logsByDay[day].orEmpty().associateBy { it.prayerType }
        AlertDialog(
            onDismissRequest = { editingEpochDay = null },
            title = { Text(formatEpochDayLabel(day, todayEpochDay)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrayerType.ordered.forEach { prayer ->
                        val cur = dayLogs[prayer.name]?.status?.let {
                            runCatching { SalahStatus.valueOf(it) }.getOrNull()
                        } ?: SalahStatus.PENDING
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prayer.displayName, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = cur == SalahStatus.ON_TIME,
                                    onClick = { onLogSalahForDay(day, prayer, SalahStatus.ON_TIME) },
                                    label = { Text("On Time") }
                                )
                                FilterChip(
                                    selected = cur == SalahStatus.LATE,
                                    onClick = { onLogSalahForDay(day, prayer, SalahStatus.LATE) },
                                    label = { Text("Late") }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingEpochDay = null }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun MonthlyFiveDotChunkCard(
    chunk: MonthChunk,
    todayEpochDay: Long,
    logsByDay: Map<Long, List<SalahLogEntity>>,
    onDayClick: (Long) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val errorCol = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
    val pendingCol = MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
    val cellBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    val todayRing = MaterialTheme.colorScheme.tertiary

    val totalCells = chunk.firstDayOffset + chunk.daysCount
    val rows = (totalCells + 6) / 7
    val cellHeightDp = 36.dp
    val canvasHeight = cellHeightDp * rows

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier
            .width(268.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = chunk.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { wd ->
                    Text(
                        text = wd,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Single lightweight Canvas rendering all days × 5 prayer dots
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeight)
                    .pointerInput(chunk) {
                        detectTapGestures { offset ->
                            val colW = size.width / 7f
                            val rowH = size.height / rows.toFloat()
                            val col = (offset.x / colW).toInt().coerceIn(0, 6)
                            val row = (offset.y / rowH).toInt().coerceIn(0, rows - 1)
                            val idx = row * 7 + col - chunk.firstDayOffset
                            if (idx in 0 until chunk.daysCount) {
                                onDayClick(chunk.firstEpochDay + idx)
                            }
                        }
                    }
            ) {
                val colW = size.width / 7f
                val rowH = size.height / rows.toFloat()
                val pad = 3.dp.toPx()
                val dotR = 2.6.dp.toPx()

                for (dayIdx in 0 until chunk.daysCount) {
                    val slot = chunk.firstDayOffset + dayIdx
                    val col = slot % 7
                    val row = slot / 7
                    val left = col * colW + pad
                    val top = row * rowH + pad
                    val cw = colW - pad * 2f
                    val ch = rowH - pad * 2f
                    val epochDay = chunk.firstEpochDay + dayIdx

                    drawRoundRect(
                        color = cellBg,
                        topLeft = Offset(left, top),
                        size = Size(cw, ch),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                    )
                    if (epochDay == todayEpochDay) {
                        drawRoundRect(
                            color = todayRing,
                            topLeft = Offset(left, top),
                            size = Size(cw, ch),
                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    val dayMap = logsByDay[epochDay]?.associateBy { it.prayerType }.orEmpty()
                    // 5 dots arranged in 2 neat rows: 3 top (Fajr, Dhuhr, Asr) + 2 bottom (Maghrib, Isha)
                    val cx = left + cw / 2f
                    val cy = top + ch / 2f
                    val dx = cw * 0.25f
                    val dy = ch * 0.20f
                    val dotCenters = arrayOf(
                        Offset(cx - dx, cy - dy),
                        Offset(cx, cy - dy),
                        Offset(cx + dx, cy - dy),
                        Offset(cx - dx * 0.55f, cy + dy),
                        Offset(cx + dx * 0.55f, cy + dy)
                    )
                    PrayerType.ordered.forEachIndexed { pIdx, prayer ->
                        val statusStr = dayMap[prayer.name]?.status
                        val dotColor = when (statusStr) {
                            SalahStatus.ON_TIME.name -> primary
                            SalahStatus.LATE.name -> tertiary
                            SalahStatus.MISSED.name -> errorCol
                            else -> pendingCol
                        }
                        drawCircle(
                            color = dotColor,
                            radius = dotR,
                            center = dotCenters[pIdx]
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DotLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AnimatedSalahBarAndLineGraph(
    points: List<GraphBarPoint>,
    period: GraphPeriod
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    var animTarget by remember(period, points) { mutableFloatStateOf(0f) }
    LaunchedEffect(period, points) {
        animTarget = 0f
        delay(20L)
        animTarget = 1f
    }
    val progressAnim by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 360f),
        label = "graphBars"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            val w = size.width
            val h = size.height - 10f
            for (level in 1..4) {
                val y = h - (h * level / 4f)
                drawLine(outline, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }

            if (points.isEmpty()) return@Canvas
            val slotW = w / points.size.toFloat()
            val barW = (slotW * 0.56f).coerceAtMost(28.dp.toPx())
            val linePath = Path()

            points.forEachIndexed { idx, pt ->
                val cx = slotW * idx + slotW / 2f
                val onH = (pt.onTimeRatio * progressAnim).coerceIn(0f, 1f) * h
                val lateH = (pt.lateRatio * progressAnim).coerceIn(0f, 1f) * h

                if (onH > 0f) {
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(cx - barW / 2f, h - onH),
                        size = Size(barW, onH),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }
                if (lateH > 0f) {
                    drawRoundRect(
                        color = tertiary,
                        topLeft = Offset(cx - barW / 2f, (h - onH - lateH).coerceAtLeast(0f)),
                        size = Size(barW, lateH),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }

                val topY = h - (pt.totalRatio * progressAnim).coerceIn(0f, 1f) * h
                if (idx == 0) linePath.moveTo(cx, topY) else linePath.lineTo(cx, topY)
            }

            drawPath(
                path = linePath,
                color = tertiary,
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }

        // Crisp x-axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val step = when {
                points.size > 20 -> 5
                points.size > 10 -> 2
                else -> 1
            }
            points.forEachIndexed { idx, pt ->
                if (idx % step == 0 || idx == points.lastIndex) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoodDeedsView(
    allHabits: List<HabitEntity>,
    todayHabits: List<HabitWithProgress>,
    allHabitLogs: List<HabitLogEntity>,
    openCatalogOnStart: Boolean,
    onDismissCatalogStart: () -> Unit,
    onToggleHabit: (HabitWithProgress) -> Unit,
    onSetHabitEnabled: (Long, Boolean) -> Unit,
    onAddCustomHabit: (String, String, HabitCategory, Int, String) -> Unit,
    onDeleteCustomHabit: (Long) -> Unit
) {
    var showCatalogDialog by remember(openCatalogOnStart) { mutableStateOf(openCatalogOnStart) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val completedTotal = remember(allHabitLogs) { allHabitLogs.count { it.completed } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your Chosen Good Deeds",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${todayHabits.count { it.completed }}/${todayHabits.size} done today • $completedTotal lifetime deeds planted",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedButton(
                        onClick = { showCatalogDialog = true },
                        modifier = Modifier.testTag("choose_good_deeds_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Choose")
                    }
                }
            }
        }

        items(todayHabits, key = { it.habit.id }) { item ->
            val rowBg by animateColorAsState(
                targetValue = if (item.completed) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                animationSpec = spring(stiffness = 450f),
                label = "goodDeedBg"
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleHabit(item) }
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                color = rowBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (item.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.habit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = item.habit.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (item.habit.isCustom) {
                        IconButton(onClick = { onDeleteCustomHabit(item.habit.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom deed")
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showCustomDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_custom_deed_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Custom Good Deed")
            }
        }
    }

    if (showCatalogDialog) {
        AlertDialog(
            onDismissRequest = {
                showCatalogDialog = false
                onDismissCatalogStart()
            },
            title = { Text("Choose Good Deeds to Track") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allHabits, key = { it.id }) { habit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSetHabitEnabled(habit.id, !habit.isEnabled) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = habit.isEnabled,
                                onCheckedChange = { onSetHabitEnabled(habit.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(habit.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    habit.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showCatalogDialog = false
                    onDismissCatalogStart()
                }) {
                    Text("Done")
                }
            }
        )
    }

    if (showCustomDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(HabitCategory.CUSTOM) }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("New Good Deed") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Good Deed Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            HabitCategory.QURAN_STUDY,
                            HabitCategory.ZIKR_ADHKAR,
                            HabitCategory.SELF_RESTRAINT,
                            HabitCategory.SUNNAH,
                            HabitCategory.CHARITY,
                            HabitCategory.CUSTOM
                        ).forEach { cat ->
                            FilterChip(
                                selected = selectedCat == cat,
                                onClick = { selectedCat = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddCustomHabit(title, desc, selectedCat, 1, "time")
                            showCustomDialog = false
                        }
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ZikrCounterView(
    azkaarList: List<AzkaarWithProgress>,
    onIncrement: (AzkaarEntity, Int) -> Unit,
    onReset: (AzkaarEntity) -> Unit,
    onAddCustomAzkaar: (String, String, String, String, Int) -> Unit,
    onToggleFavorite: (AzkaarEntity) -> Unit,
    onDeleteCustom: (Long) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val arabicFont = LocalArabicFontFamily.current
    var selectedAzkaarId by remember { mutableStateOf<Long?>(null) }
    var showAddCustomZikr by remember { mutableStateOf(false) }
    var pulseTrigger by remember { mutableStateOf(false) }

    val activeItem = remember(azkaarList, selectedAzkaarId) {
        azkaarList.firstOrNull { it.azkaar.id == selectedAzkaarId } ?: azkaarList.firstOrNull()
    }

    val ringScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        finishedListener = { pulseTrigger = false },
        label = "tasbihBounce"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (activeItem != null) {
            item {
                val az = activeItem.azkaar
                val targetProgress = (activeItem.currentCount.toFloat() / activeItem.targetCount.coerceAtLeast(1))
                    .coerceIn(0f, 1f)
                val animatedArc by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                    label = "tasbihArc"
                )
                val primary = MaterialTheme.colorScheme.primary
                val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = az.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = az.arabicText,
                            fontFamily = arabicFont,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (az.transliteration.isNotBlank()) {
                            Text(
                                text = az.transliteration,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (az.translation.isNotBlank()) {
                            Text(
                                text = az.translation,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "Source: ${az.sourceReference}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        Box(
                            modifier = Modifier
                                .size(190.dp)
                                .scale(ringScale)
                                .clip(CircleShape)
                                .clickable {
                                    pulseTrigger = true
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onIncrement(az, 1)
                                }
                                .testTag("tasbih_tap_circle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 16.dp.toPx()
                                drawArc(
                                    color = track,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = primary,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedArc,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${activeItem.currentCount}",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "of ${activeItem.targetCount} daily",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (activeItem.completed) {
                                    Text(
                                        text = "Goal Complete!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "Tap to count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onIncrement(az, -1) },
                                enabled = activeItem.currentCount > 0
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Undo 1")
                                Spacer(Modifier.width(4.dp))
                                Text("-1")
                            }
                            OutlinedButton(onClick = { onReset(az) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset today")
                                Spacer(Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Authentic Azkaar & Custom",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showAddCustomZikr = true },
                    modifier = Modifier.testTag("add_custom_zikr_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Custom")
                }
            }
        }

        items(azkaarList, key = { it.azkaar.id }) { item ->
            val az = item.azkaar
            val isSelected = activeItem?.azkaar?.id == az.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { selectedAzkaarId = az.id }
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp)
                    ),
                color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = az.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = az.arabicText,
                            fontFamily = arabicFont,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${az.sourceReference} • ${item.currentCount}/${item.targetCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.completed) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Completed today",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(az) }) {
                            Icon(
                                imageVector = if (az.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite Zikr",
                                tint = if (az.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (az.isCustom) {
                            IconButton(onClick = { onDeleteCustom(az.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom zikr")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomZikr) {
        var title by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var translit by remember { mutableStateOf("") }
        var translation by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("33") }

        AlertDialog(
            onDismissRequest = { showAddCustomZikr = false },
            title = { Text("Add Custom Zikr") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title (e.g., Ya Hayyu Ya Qayyum)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text("Arabic Text (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = translit,
                        onValueChange = { translit = it },
                        label = { Text("Transliteration (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = translation,
                        onValueChange = { translation = it },
                        label = { Text("Meaning (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Daily Target Count") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = targetText.toIntOrNull()?.coerceIn(1, 10000) ?: 33
                    if (title.isNotBlank()) {
                        onAddCustomAzkaar(title, arabic, translit, translation, target)
                        showAddCustomZikr = false
                    }
                }) { Text("Save Zikr") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomZikr = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

private fun buildRecentMonthChunks(count: Int): List<MonthChunk> {
    val fmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val result = ArrayList<MonthChunk>(count)
    val base = Calendar.getInstance()
    for (i in 0 until count) {
        val cal = (base.clone() as Calendar).apply {
            add(Calendar.MONTH, -i)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val offset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val epochDay = PrayerTimeCalculator.epochDayFor(cal)
        result.add(
            MonthChunk(
                year = year,
                monthZeroBased = month,
                title = fmt.format(cal.time),
                daysCount = daysInMonth,
                firstDayOffset = offset,
                firstEpochDay = epochDay
            )
        )
    }
    return result
}

private fun buildGraphSeries(
    period: GraphPeriod,
    todayEpochDay: Long,
    logsByDay: Map<Long, List<SalahLogEntity>>
): List<GraphBarPoint> {
    return when (period) {
        GraphPeriod.WEEKLY -> {
            val fmt = SimpleDateFormat("EEE", Locale.getDefault())
            (6 downTo 0).map { offset ->
                val day = todayEpochDay - offset
                val dayLogs = logsByDay[day].orEmpty()
                val onTime = dayLogs.count { it.status == SalahStatus.ON_TIME.name }
                val late = dayLogs.count { it.status == SalahStatus.LATE.name }
                val label = fmt.format(Date(day * 86_400_000L + 43_200_000L))
                GraphBarPoint(
                    label = label,
                    onTimeRatio = onTime / 5f,
                    lateRatio = late / 5f,
                    totalRatio = (onTime + late).coerceAtMost(5) / 5f
                )
            }
        }
        GraphPeriod.MONTHLY -> {
            val fmt = SimpleDateFormat("d", Locale.getDefault())
            (29 downTo 0).map { offset ->
                val day = todayEpochDay - offset
                val dayLogs = logsByDay[day].orEmpty()
                val onTime = dayLogs.count { it.status == SalahStatus.ON_TIME.name }
                val late = dayLogs.count { it.status == SalahStatus.LATE.name }
                val label = fmt.format(Date(day * 86_400_000L + 43_200_000L))
                GraphBarPoint(
                    label = label,
                    onTimeRatio = onTime / 5f,
                    lateRatio = late / 5f,
                    totalRatio = (onTime + late).coerceAtMost(5) / 5f
                )
            }
        }
        GraphPeriod.ANNUAL -> {
            val fmt = SimpleDateFormat("MMM", Locale.getDefault())
            val base = Calendar.getInstance()
            (11 downTo 0).map { mOffset ->
                val cal = (base.clone() as Calendar).apply {
                    add(Calendar.MONTH, -mOffset)
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startEpoch = PrayerTimeCalculator.epochDayFor(cal)
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val maxPrayers = (daysInMonth * 5).toFloat()
                var onTime = 0
                var late = 0
                for (d in 0 until daysInMonth) {
                    val dayLogs = logsByDay[startEpoch + d].orEmpty()
                    onTime += dayLogs.count { it.status == SalahStatus.ON_TIME.name }
                    late += dayLogs.count { it.status == SalahStatus.LATE.name }
                }
                GraphBarPoint(
                    label = fmt.format(cal.time),
                    onTimeRatio = onTime / maxPrayers,
                    lateRatio = late / maxPrayers,
                    totalRatio = ((onTime + late) / maxPrayers).coerceIn(0f, 1f)
                )
            }
        }
    }
}

private fun formatEpochDayLabel(epochDay: Long, todayEpochDay: Long): String {
    return when (epochDay) {
        todayEpochDay -> "Today"
        todayEpochDay - 1 -> "Yesterday"
        else -> {
            val millis = epochDay * 86_400_000L + 43_200_000L
            SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(millis))
        }
    }
}
