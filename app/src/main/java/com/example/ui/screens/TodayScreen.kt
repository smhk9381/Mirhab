package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.SalahLogEntity
import com.example.data.local.UserPreferences
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.PrayerType
import com.example.data.model.SalahStatus
import com.example.data.repo.HabitWithProgress
import com.example.data.repo.SalahCompletionResult
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.theme.LocalArabicFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun TodayScreen(
    preferences: UserPreferences,
    prayerTimes: DailyPrayerTimes,
    todayEpochDay: Long,
    salahLogs: List<SalahLogEntity>,
    todayHabits: List<HabitWithProgress>,
    currentStreak: Int,
    streakCelebration: SalahCompletionResult?,
    onDismissCelebration: () -> Unit,
    onLogSalah: (PrayerType, SalahStatus) -> Unit,
    onToggleHabit: (HabitWithProgress) -> Unit,
    onDetectLocation: () -> Unit,
    onOpenZikrCounter: () -> Unit,
    onManageDeeds: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showQiblaDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectLocation()
        }
    }

    val todayMap = remember(salahLogs, todayEpochDay) {
        salahLogs.filter { it.dateEpochDay == todayEpochDay }
            .associateBy { it.prayerType }
    }

    val nextPrayerInitial = remember(prayerTimes) {
        findNextPrayer(prayerTimes, System.currentTimeMillis()).first
    }

    val completedCountToday = remember(todayMap) {
        PrayerType.ordered.count { p ->
            val st = todayMap[p.name]?.status?.let { s -> runCatching { SalahStatus.valueOf(s) }.getOrNull() }
            st?.isCompleted == true
        }
    }

    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sanctuary Hero Card (countdown ticker isolated inside)
        item(key = "hero_card") {
            SanctuaryHeroCard(
                preferences = preferences,
                prayerTimes = prayerTimes,
                currentStreak = currentStreak,
                completedCountToday = completedCountToday,
                timeFmt = timeFmt,
                onRefreshLocation = {
                    val hasLoc = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasLoc) {
                        onDetectLocation()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                onOpenQibla = { showQiblaDialog = true }
            )
        }

        // Immediate +1 Salah Streak & Garden Celebration Card
        item(key = "celebration_banner") {
            AnimatedVisibility(
                visible = streakCelebration != null,
                enter = fadeIn() + scaleIn(animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f)),
                exit = fadeOut() + scaleOut()
            ) {
                streakCelebration?.let { res ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("streak_celebration_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Whatshot,
                                    contentDescription = "Streak incremented",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${res.prayer.displayName} Logged • Streak ${res.newStreak} (+1)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                val plantText = res.plantedSpeciesLabel?.let {
                                    "+1 $it planted in your Digital Garden"
                                } ?: "May Allah accept your Salah."
                                Text(
                                    text = plantText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = onDismissCelebration) {
                                Text("Nice")
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Salah Schedule & "I Prayed" Action List
        item(key = "salah_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Salah",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sunrise ${timeFmt.format(Date(prayerTimes.sunriseMillis))}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(PrayerType.ordered, key = { it.name }) { prayer ->
            val log = todayMap[prayer.name]
            val status = log?.status?.let { runCatching { SalahStatus.valueOf(it) }.getOrNull() }
                ?: SalahStatus.PENDING
            val prayerMillis = prayerTimes.timeFor(prayer)
            val isNext = prayer == nextPrayerInitial

            PrayerScheduleRow(
                prayer = prayer,
                timeFormatted = timeFmt.format(Date(prayerMillis)),
                status = status,
                isNext = isNext,
                onTapPrayed = {
                    val nextStatus = if (status.isCompleted) SalahStatus.PENDING else SalahStatus.ON_TIME
                    onLogSalah(prayer, nextStatus)
                },
                onMarkLate = { onLogSalah(prayer, SalahStatus.LATE) }
            )
        }

        // 3. Today's Good Deeds & Quick Zikr Counter
        item(key = "deeds_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good Deeds & Zikr",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Each deed plants 1 flower in your garden",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(
                        onClick = onOpenZikrCounter,
                        leadingIcon = {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Zikr") },
                        modifier = Modifier.testTag("today_open_zikr_chip")
                    )
                    IconButton(onClick = onManageDeeds) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Choose Good Deeds")
                    }
                }
            }
        }

        if (todayHabits.isEmpty()) {
            item(key = "deeds_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No good deeds selected yet.")
                        OutlinedButton(onClick = onManageDeeds) {
                            Text("Choose Good Deeds to Track")
                        }
                    }
                }
            }
        } else {
            items(todayHabits, key = { it.habit.id }) { item ->
                GoodDeedChecklistRow(
                    item = item,
                    onToggle = { onToggleHabit(item) }
                )
            }
        }

        item(key = "bottom_spacer") { Spacer(Modifier.height(16.dp)) }
    }

    if (showQiblaDialog) {
        QiblaCompassDialog(
            latitude = preferences.latitude,
            longitude = preferences.longitude,
            cityName = preferences.cityName,
            onDismiss = { showQiblaDialog = false }
        )
    }
}

@Composable
private fun SanctuaryHeroCard(
    preferences: UserPreferences,
    prayerTimes: DailyPrayerTimes,
    currentStreak: Int,
    completedCountToday: Int,
    timeFmt: SimpleDateFormat,
    onRefreshLocation: () -> Unit,
    onOpenQibla: () -> Unit
) {
    val arabicFont = LocalArabicFontFamily.current
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val animatedStreak by animateIntAsState(
        targetValue = currentStreak,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "streakNumber"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = (completedCountToday / 5f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "todayProgress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.16f),
                            tertiary.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onRefreshLocation)
                            .padding(vertical = 4.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (preferences.locationConfigured) Icons.Rounded.LocationOn else Icons.Rounded.MyLocation,
                            contentDescription = "Update Location",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = preferences.cityName,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                imageVector = Icons.Rounded.Whatshot,
                                contentDescription = "Salah Streak",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$animatedStreak Streak",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = prayerTimes.hijriDateFormatted,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                )

                // Isolated 1-second timer composable so parent stays 0-recomposition
                LivePrayerCountdownRow(
                    prayerTimes = prayerTimes,
                    timeFmt = timeFmt,
                    arabicFont = arabicFont,
                    onOpenQibla = onOpenQibla
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$completedCountToday of 5 prayers logged today",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "${(completedCountToday * 20)}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun LivePrayerCountdownRow(
    prayerTimes: DailyPrayerTimes,
    timeFmt: SimpleDateFormat,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onOpenQibla: () -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(prayerTimes) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val (nextPrayer, remainingMillis, _) = findNextPrayer(prayerTimes, now)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Next Salah • ${nextPrayer.displayName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = formatCountdown(remainingMillis),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Adhan at ${timeFmt.format(Date(prayerTimes.timeFor(nextPrayer)))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = nextPrayer.arabicName,
                fontFamily = arabicFont,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.height(6.dp))
            FilledTonalButton(
                onClick = onOpenQibla,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("qibla_button")
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Qibla", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun PrayerScheduleRow(
    prayer: PrayerType,
    timeFormatted: String,
    status: SalahStatus,
    isNext: Boolean,
    onTapPrayed: () -> Unit,
    onMarkLate: () -> Unit
) {
    val arabicFont = LocalArabicFontFamily.current
    val targetContainer = when {
        status.isCompleted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        isNext -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }
    val container by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = spring(stiffness = 450f),
        label = "prayerRowColor"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (status.isCompleted) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "prayerBtnScale"
    )
    val borderColor = if (isNext && !status.isCompleted) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = container
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (status.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prayer.arabicName.take(3),
                        fontFamily = arabicFont,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = prayer.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isNext && !status.isCompleted) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "NEXT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (status.isCompleted) "$timeFormatted • ${status.label}" else timeFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!status.isCompleted) {
                    IconButton(onClick = onMarkLate) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Mark ${prayer.displayName} late",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onTapPrayed,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = if (status.isCompleted) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors()
                    },
                    modifier = Modifier
                        .scale(checkScale)
                        .testTag("pray_${prayer.name.lowercase()}_button")
                ) {
                    Icon(
                        imageVector = if (status.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (status.isCompleted) "Prayed" else "I Prayed")
                }
            }
        }
    }
}

@Composable
private fun GoodDeedChecklistRow(
    item: HabitWithProgress,
    onToggle: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (item.completed) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = 450f),
        label = "deedBg"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(16.dp)
            )
            .testTag("deed_row_${item.habit.catalogKey}"),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (item.completed) "Completed" else "Incomplete",
                tint = if (item.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.habit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.habit.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun QiblaCompassDialog(
    latitude: Double,
    longitude: Double,
    cityName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val qiblaBearing = remember(latitude, longitude) {
        PrayerTimeCalculator.calculateQiblaBearingDegrees(latitude, longitude)
    }
    var azimuthDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasG = false
        var hasM = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    hasG = true
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    hasM = true
                }
                if (hasG && hasM) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orient = FloatArray(3)
                        SensorManager.getOrientation(r, orient)
                        val deg = (Math.toDegrees(orient[0].toDouble()).toFloat() + 360f) % 360f
                        azimuthDeg = deg
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accel != null && magnet != null) {
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm.unregisterListener(listener) }
    }

    val relativeQibla = (qiblaBearing - azimuthDeg + 360f) % 360f
    val aligned = abs(((relativeQibla + 180f) % 360f) - 180f) < 8f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Qibla Compass") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$cityName • ${qiblaBearing.toInt()}° from North",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val primary = MaterialTheme.colorScheme.primary
                val tertiary = MaterialTheme.colorScheme.tertiary
                val outline = MaterialTheme.colorScheme.outline
                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f - 10f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = if (aligned) primary else outline,
                            radius = radius,
                            center = center,
                            style = Stroke(width = 6f)
                        )
                        rotate(degrees = relativeQibla, pivot = center) {
                            drawLine(
                                color = tertiary,
                                start = center,
                                end = Offset(center.x, center.y - radius + 16f),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = primary,
                                radius = 12f,
                                center = Offset(center.x, center.y - radius + 18f)
                            )
                        }
                    }
                }
                Text(
                    text = if (aligned) "Facing Qibla!" else "Rotate phone until gold needle points up",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (aligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

private fun findNextPrayer(
    schedule: DailyPrayerTimes,
    nowMillis: Long
): Triple<PrayerType, Long, Float> {
    val list = PrayerType.ordered
    for (p in list) {
        val t = schedule.timeFor(p)
        if (t > nowMillis) {
            return Triple(p, t - nowMillis, 0.5f)
        }
    }
    val tomorrowFajr = schedule.fajrMillis + 86_400_000L
    return Triple(PrayerType.FAJR, (tomorrowFajr - nowMillis).coerceAtLeast(0L), 0.1f)
}

private fun formatCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return "%02d:%02d:%02d".format(h, m, s)
}
