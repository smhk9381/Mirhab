package com.example.blocker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.LockOverlayStyle
import com.example.data.model.PrayerType
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalMihrabVisualStyle
import com.example.ui.theme.mihrabGlassCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LockVerseItem(
    val arabic: String,
    val translation: String,
    val reference: String
)

data class LockDuaItem(
    val arabic: String,
    val transliteration: String,
    val translation: String
)

data class LockQuizItem(
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class TasbihStage(
    val arabic: String,
    val transliteration: String,
    val target: Int = 3
)

object LockOverlayCatalog {
    val tasbihStages = listOf(
        TasbihStage("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", 3),
        TasbihStage("سُبْحَانَ اللَّهِ", "SubhanAllah", 3),
        TasbihStage("الْحَمْدُ لِلَّهِ", "Alhamdulillah", 3),
        TasbihStage("اللَّهُ أَكْبَرُ", "Allahu Akbar", 3)
    )

    val verses = listOf(
        LockVerseItem(
            arabic = "وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنتُمُ الْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ",
            translation = "\"And faint not, nor grieve; ye shall overcome, if ye are believers.\"",
            reference = "Quran 3:139"
        ),
        LockVerseItem(
            arabic = "أَقِمِ الصَّلَاةَ لِذِكْرِي",
            translation = "\"Establish prayer for My remembrance.\"",
            reference = "Quran 20:14"
        ),
        LockVerseItem(
            arabic = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
            translation = "\"And seek help through patience and prayer.\"",
            reference = "Quran 2:45"
        ),
        LockVerseItem(
            arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translation = "\"Unquestionably, by the remembrance of Allah hearts are assured.\"",
            reference = "Quran 13:28"
        )
    )

    val duas = listOf(
        LockDuaItem(
            arabic = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            transliteration = "Rabbi-j'alni muqimas-salati wa min dhurriyyati rabbana wa taqabbal du'a",
            translation = "\"My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication.\""
        ),
        LockDuaItem(
            arabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            transliteration = "Allahumma a'inni 'ala dhikrika wa shukrika wa husni 'ibadatik",
            translation = "\"O Allah, help me to remember You, give thanks to You, and worship You in the best manner.\""
        ),
        LockDuaItem(
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            translation = "\"Our Lord, grant us good in this world, good in the Hereafter, and protect us from the Fire.\""
        )
    )

    val quizzes = listOf(
        LockQuizItem(
            category = "Seerah",
            question = "In which city was Prophet Muhammad ﷺ born?",
            options = listOf("Makkah", "Madinah", "Ta'if"),
            correctIndex = 0
        ),
        LockQuizItem(
            category = "Salah",
            question = "Which prayer is offered immediately after sunset?",
            options = listOf("Asr", "Maghrib", "Isha"),
            correctIndex = 1
        ),
        LockQuizItem(
            category = "Quran",
            question = "Which Surah is known as the opening chapter of the Quran?",
            options = listOf("Al-Ikhlas", "Al-Baqarah", "Al-Fatihah"),
            correctIndex = 2
        ),
        LockQuizItem(
            category = "Salah",
            question = "How many obligatory Fard rak'ahs are in Dhuhr?",
            options = listOf("2 rak'ahs", "4 rak'ahs", "3 rak'ahs"),
            correctIndex = 1
        )
    )
}

fun prayerIconFor(prayer: PrayerType): ImageVector = when (prayer) {
    PrayerType.FAJR -> Icons.Rounded.WbTwilight
    PrayerType.DHUHR -> Icons.Rounded.WbSunny
    PrayerType.ASR -> Icons.Rounded.WbSunny
    PrayerType.MAGHRIB -> Icons.Rounded.NightsStay
    PrayerType.ISHA -> Icons.Rounded.Bedtime
}

data class PrayerRemainingInfo(
    val remainingMillis: Long,
    val progress: Float,
    val formattedShort: String,
    val formattedClock: String
)

fun computePrayerRemaining(
    prayer: PrayerType,
    prayerTimes: DailyPrayerTimes,
    nowMillis: Long = System.currentTimeMillis()
): PrayerRemainingInfo {
    val start = prayerTimes.timeFor(prayer)
    val nextBoundary = when (prayer) {
        PrayerType.FAJR -> prayerTimes.sunriseMillis
        PrayerType.DHUHR -> prayerTimes.asrMillis
        PrayerType.ASR -> prayerTimes.maghribMillis
        PrayerType.MAGHRIB -> prayerTimes.ishaMillis
        PrayerType.ISHA -> start + 4 * 3600_000L
    }
    val window = (nextBoundary - start).coerceAtLeast(30 * 60_000L)
    val rawRemaining = (nextBoundary - nowMillis).coerceAtLeast(0L)
    val remaining = if (rawRemaining == 0L) 45 * 60_000L else rawRemaining
    val elapsedFraction = (1f - (remaining.toFloat() / window.toFloat())).coerceIn(0.05f, 0.98f)

    val totalSec = remaining / 1000L
    val hours = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L

    val shortStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    val clockStr = "%d:%02d:%02d".format(hours, mins, secs)
    return PrayerRemainingInfo(
        remainingMillis = remaining,
        progress = elapsedFraction,
        formattedShort = shortStr,
        formattedClock = clockStr
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveLockOverlayContent(
    style: LockOverlayStyle,
    prayer: PrayerType,
    prayerTimes: DailyPrayerTimes,
    isHardLock: Boolean,
    requiresMat: Boolean,
    hasReferenceMat: Boolean,
    isPreview: Boolean,
    onConfirmPrayed: () -> Unit,
    onOpenMatVerifier: () -> Unit,
    onSnooze: (Int) -> Unit,
    onExitPreview: () -> Unit
) {
    val visualStyle = LocalMihrabVisualStyle.current
    val arabicFont = LocalArabicFontFamily.current

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(style) {
        while (isActive) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val remainingInfo = remember(prayer, prayerTimes, nowMillis) {
        computePrayerRemaining(prayer, prayerTimes, nowMillis)
    }

    var showSnoozeOptions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (style) {
            LockOverlayStyle.CLASSIC -> {
                ClassicOverlayBody(
                    prayer = prayer,
                    remainingInfo = remainingInfo,
                    isHardLock = isHardLock,
                    isPreview = isPreview
                )
            }

            LockOverlayStyle.TASBIH_COUNTER -> {
                TasbihOverlayBody(
                    prayer = prayer,
                    arabicFont = arabicFont
                )
            }

            LockOverlayStyle.COUNTDOWN -> {
                CountdownOverlayBody(
                    prayer = prayer,
                    remainingInfo = remainingInfo
                )
            }

            LockOverlayStyle.TODAYS_PRAYERS -> {
                TodaysPrayersOverlayBody(
                    activePrayer = prayer,
                    prayerTimes = prayerTimes
                )
            }

            LockOverlayStyle.TYPE_WALLAH -> {
                TypeWallahOverlayBody(
                    prayer = prayer,
                    requiresMat = requiresMat,
                    onVerifiedWallah = {
                        if (requiresMat) onOpenMatVerifier() else onConfirmPrayed()
                    }
                )
            }

            LockOverlayStyle.PLEDGE_RING -> {
                PledgeRingOverlayBody(
                    prayer = prayer,
                    arabicFont = arabicFont,
                    onPledgeCompleted = {
                        if (requiresMat) onOpenMatVerifier() else onConfirmPrayed()
                    }
                )
            }

            LockOverlayStyle.QURAN_VERSE -> {
                QuranVerseOverlayBody(
                    prayer = prayer,
                    remainingInfo = remainingInfo,
                    arabicFont = arabicFont
                )
            }

            LockOverlayStyle.ISLAMIC_QUIZ -> {
                IslamicQuizOverlayBody(
                    prayer = prayer,
                    remainingInfo = remainingInfo
                )
            }

            LockOverlayStyle.DUA_FOR_TODAY -> {
                DuaForTodayOverlayBody(
                    prayer = prayer,
                    remainingInfo = remainingInfo,
                    arabicFont = arabicFont
                )
            }
        }

        // Action buttons: Type Wallah and Pledge Ring confirm directly above (unless mat required),
        // while the remaining 7 styles show the standard primary confirm + mat check + Soft Lock snooze.
        val usesInlineConfirmationOnly =
            (style == LockOverlayStyle.TYPE_WALLAH || style == LockOverlayStyle.PLEDGE_RING) && !requiresMat

        if (!usesInlineConfirmationOnly && !requiresMat) {
            Button(
                onClick = onConfirmPrayed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("lock_i_prayed_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (style == LockOverlayStyle.CLASSIC ||
                        style == LockOverlayStyle.COUNTDOWN ||
                        style == LockOverlayStyle.TODAYS_PRAYERS
                    ) {
                        "I've Prayed Wallah"
                    } else {
                        "I've Prayed (+1 Streak)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (hasReferenceMat) {
            val matBtnModifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("lock_verify_mat_button")
            if (requiresMat) {
                Button(
                    onClick = onOpenMatVerifier,
                    modifier = matBtnModifier,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Picture of Prayer Mat")
                }
            } else {
                OutlinedButton(
                    onClick = onOpenMatVerifier,
                    modifier = matBtnModifier,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Verify with Prayer Mat Photo")
                }
            }
        }

        if (!isHardLock) {
            if (!showSnoozeOptions) {
                OutlinedButton(
                    onClick = { showSnoozeOptions = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("remind_me_later_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = visualStyle.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Remind Me Later")
                }
            } else {
                Text(
                    text = "Snooze Soft Lock for",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 20).forEach { mins ->
                        AssistChip(
                            onClick = { onSnooze(mins) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Snooze,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("${mins}m") },
                            modifier = Modifier.testTag("snooze_${mins}m_chip")
                        )
                    }
                }
            }
        } else if (isPreview) {
            TextButton(onClick = onExitPreview) {
                Text("Exit Preview")
            }
        }
    }
}

@Composable
private fun ClassicOverlayBody(
    prayer: PrayerType,
    remainingInfo: PrayerRemainingInfo,
    isHardLock: Boolean,
    isPreview: Boolean
) {
    val arabicFont = LocalArabicFontFamily.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isHardLock) Icons.Rounded.Lock else prayerIconFor(prayer),
                contentDescription = prayer.displayName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = if (isPreview) "It's time to pray (Preview):" else "It's time to pray:",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = prayerIconFor(prayer),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = prayer.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = prayer.arabicName,
            fontFamily = arabicFont,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Remaining Time: ${remainingInfo.formattedShort}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        LinearProgressIndicator(
            progress = { remainingInfo.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun TasbihOverlayBody(
    prayer: PrayerType,
    arabicFont: androidx.compose.ui.text.font.FontFamily
) {
    val haptic = LocalHapticFeedback.current
    val stages = LockOverlayCatalog.tasbihStages
    var stageIndex by remember { mutableIntStateOf(0) }
    var stageCount by remember { mutableIntStateOf(0) }
    var allDone by remember { mutableStateOf(false) }

    val pulseScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val visualStyle = LocalMihrabVisualStyle.current

    val currentStage = stages[stageIndex]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .mihrabGlassCard(visualStyle, cornerDp = 24.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {
                    pulseScale.snapTo(1.08f)
                    pulseScale.animateTo(1f, spring(dampingRatio = 0.55f))
                }
                if (!allDone) {
                    val next = stageCount + 1
                    if (next >= currentStage.target) {
                        if (stageIndex + 1 < stages.size) {
                            stageIndex += 1
                            stageCount = 0
                        } else {
                            stageCount = currentStage.target
                            allDone = true
                        }
                    } else {
                        stageCount = next
                    }
                }
            }
            .padding(20.dp)
            .testTag("lock_tasbih_tap_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${prayer.displayName} • ${prayer.arabicName}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary
        )
        Text(
            text = currentStage.arabic,
            fontFamily = arabicFont,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = currentStage.transliteration,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (allDone) "12 / 12" else "$stageCount",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.scale(pulseScale.value)
        )
        Text(
            text = if (allDone) "Dhikr Complete • Masha'Allah" else "$stageCount of ${currentStage.target}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            stages.forEachIndexed { idx, st ->
                val completed = allDone || idx < stageIndex
                val active = !allDone && idx == stageIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    completed -> MaterialTheme.colorScheme.primary
                                    active -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                }
                            )
                    )
                    Text(
                        text = st.transliteration,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (active || completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                    text = if (allDone) "Tap below to confirm prayer" else "Tap anywhere on card to count",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun CountdownOverlayBody(
    prayer: PrayerType,
    remainingInfo: PrayerRemainingInfo
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = prayerIconFor(prayer),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "It's time to pray: ${prayer.displayName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = remainingInfo.formattedClock,
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Remaining Time:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { remainingInfo.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun TodaysPrayersOverlayBody(
    activePrayer: PrayerType,
    prayerTimes: DailyPrayerTimes
) {
    val visualStyle = LocalMihrabVisualStyle.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "It's time to pray:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = activePrayer.displayName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mihrabGlassCard(visualStyle, cornerDp = 22.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerType.ordered.forEach { item ->
                val isCurrent = item == activePrayer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            else Color.Transparent
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val formattedTime = remember(prayerTimes, item) {
                        SimpleDateFormat("h:mm a", Locale.getDefault())
                            .format(Date(prayerTimes.timeFor(item)))
                    }
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeWallahOverlayBody(
    prayer: PrayerType,
    requiresMat: Boolean,
    onVerifiedWallah: () -> Unit
) {
    var typedText by remember { mutableStateOf("") }
    val isReady = typedText.trim().equals("WALLAH", ignoreCase = true)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = prayerIconFor(prayer),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = prayer.displayName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "Confirm before Allah that you have prayed.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Type \"WALLAH\" to confirm",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = typedText,
            onValueChange = { input ->
                typedText = input.uppercase()
                if (input.trim().equals("WALLAH", ignoreCase = true) && !requiresMat) {
                    onVerifiedWallah()
                }
            },
            placeholder = {
                Text(
                    text = "W A L L A H",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (isReady) onVerifiedWallah()
                }
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("type_wallah_input")
        )

        if (!requiresMat) {
            Button(
                onClick = onVerifiedWallah,
                enabled = isReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("type_wallah_confirm_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isReady) "Confirm & Unlock" else "Type WALLAH above",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PledgeRingOverlayBody(
    prayer: PrayerType,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onPledgeCompleted: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(isHolding) {
        if (isHolding) {
            while (isActive && holdProgress < 1f) {
                delay(24L)
                holdProgress = (holdProgress + 0.018f).coerceAtMost(1f)
                if (holdProgress >= 1f) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPledgeCompleted()
                    break
                }
            }
        } else {
            while (isActive && holdProgress > 0f) {
                delay(20L)
                holdProgress = (holdProgress - 0.04f).coerceAtLeast(0f)
            }
        }
    }

    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(prayerIconFor(prayer), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Text(prayer.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "It's time to pray:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val scale by animateFloatAsState(
            targetValue = if (isHolding) 1.05f else 1f,
            animationSpec = spring(dampingRatio = 0.6f),
            label = "pledgeRingScale"
        )

        Box(
            modifier = Modifier
                .size(196.dp)
                .scale(scale)
                .clip(CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isHolding = true
                            tryAwaitRelease()
                            isHolding = false
                        }
                    )
                }
                .testTag("pledge_ring_hold_target"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * holdProgress,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = prayerIconFor(prayer),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = prayer.arabicName,
                    fontFamily = arabicFont,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isHolding) "Keep holding..." else "Press and hold to confirm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuranVerseOverlayBody(
    prayer: PrayerType,
    remainingInfo: PrayerRemainingInfo,
    arabicFont: androidx.compose.ui.text.font.FontFamily
) {
    val visualStyle = LocalMihrabVisualStyle.current
    var index by remember { mutableIntStateOf(0) }
    val verse = LockOverlayCatalog.verses[index % LockOverlayCatalog.verses.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${prayer.displayName} • ${prayer.arabicName}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Remaining Time: ${remainingInfo.formattedShort}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mihrabGlassCard(visualStyle, cornerDp = 22.dp)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "VERSE FOR TODAY",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = verse.arabic,
                fontFamily = arabicFont,
                style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 40.sp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = verse.translation,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = verse.reference,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        TextButton(onClick = { index = (index + 1) % LockOverlayCatalog.verses.size }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Next verse")
        }
    }
}

@Composable
private fun IslamicQuizOverlayBody(
    prayer: PrayerType,
    remainingInfo: PrayerRemainingInfo
) {
    val visualStyle = LocalMihrabVisualStyle.current
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember(qIndex) { mutableStateOf<Int?>(null) }
    val question = LockOverlayCatalog.quizzes[qIndex % LockOverlayCatalog.quizzes.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${prayer.displayName} • ${prayer.arabicName}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Remaining Time: ${remainingInfo.formattedShort}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = question.category,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = question.question,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LockOverlayCatalog.quizzes.indices.forEach { i ->
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (i == qIndex) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val letters = listOf("A", "B", "C")
            question.options.forEachIndexed { idx, opt ->
                val isChosen = selectedOption == idx
                val isCorrect = idx == question.correctIndex
                val bgColor by animateColorAsState(
                    targetValue = when {
                        isChosen && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                        isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        else -> visualStyle.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    label = "quizOptColor"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .border(
                            width = if (isChosen) 1.5.dp else 1.dp,
                            color = if (isChosen && isCorrect) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedOption = idx }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = letters.getOrElse(idx) { "" },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (isChosen && isCorrect) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        TextButton(onClick = { qIndex = (qIndex + 1) % LockOverlayCatalog.quizzes.size }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Next question")
        }
    }
}

@Composable
private fun DuaForTodayOverlayBody(
    prayer: PrayerType,
    remainingInfo: PrayerRemainingInfo,
    arabicFont: androidx.compose.ui.text.font.FontFamily
) {
    val visualStyle = LocalMihrabVisualStyle.current
    var index by remember { mutableIntStateOf(0) }
    val dua = LockOverlayCatalog.duas[index % LockOverlayCatalog.duas.size]

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${prayer.displayName} • ${prayer.arabicName}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Remaining Time: ${remainingInfo.formattedShort}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mihrabGlassCard(visualStyle, cornerDp = 22.dp)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "DU'A FOR TODAY",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = dua.arabic,
                fontFamily = arabicFont,
                style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 38.sp),
                textAlign = TextAlign.Center
            )
            Text(
                text = dua.transliteration,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dua.translation,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        TextButton(onClick = { index = (index + 1) % LockOverlayCatalog.duas.size }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Next du'a")
        }
    }
}

@Composable
fun LockStyleMiniPreviewCard(
    style: LockOverlayStyle,
    selected: Boolean,
    showExpandPreview: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visualStyle = LocalMihrabVisualStyle.current
    val arabicFont = LocalArabicFontFamily.current
    val cardShape = RoundedCornerShape(18.dp)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val previewBg = if (visualStyle.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0E1714), Color(0xFF070B09)))
    } else {
        Brush.verticalGradient(
            listOf(
                visualStyle.colorScheme.surface,
                visualStyle.colorScheme.primaryContainer.copy(alpha = 0.35f)
            )
        )
    }
    val textPrimary = if (visualStyle.isDark) Color(0xFFF3F6F4) else visualStyle.colorScheme.onSurface
    val textMuted = if (visualStyle.isDark) Color(0xFF9EB0A6) else visualStyle.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.tertiary

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.62f)
                .clip(cardShape)
                .background(previewBg)
                .border(width = if (selected) 2.2.dp else 1.dp, color = borderColor, shape = cardShape)
                .clickable(onClick = onSelect)
                .padding(10.dp)
                .testTag("lock_style_card_${style.name.lowercase()}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Mihrab",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )

                // Style-specific miniature interior
                when (style) {
                    LockOverlayStyle.CLASSIC -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("It's time to pray:", fontSize = 8.sp, color = textMuted)
                            Text("Asr", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text("Remaining: 2h 35m", fontSize = 8.sp, color = textMuted)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(gold)
                            )
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = true)
                    }

                    LockOverlayStyle.TASBIH_COUNTER -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("أَسْتَغْفِرُ اللَّهَ", fontFamily = arabicFont, fontSize = 15.sp, color = textPrimary)
                            Text("Astaghfirullah", fontSize = 8.sp, color = gold)
                            Text("0", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text("0 of 3", fontSize = 7.sp, color = textMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(4) { i ->
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (i == 0) gold else textMuted.copy(alpha = 0.4f))
                                    )
                                }
                            }
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = false)
                    }

                    LockOverlayStyle.COUNTDOWN -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("It's time to pray: Asr", fontSize = 8.sp, color = textMuted)
                            Text("2:35:00", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                            Text("Remaining Time", fontSize = 7.sp, color = textMuted)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(gold)
                            )
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = true)
                    }

                    LockOverlayStyle.TODAYS_PRAYERS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(textPrimary.copy(alpha = 0.06f))
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            listOf("Fajr" to "5:02", "Dhuhr" to "12:10", "Asr" to "3:30", "Maghrib" to "6:31", "Isha" to "7:50").forEach { (p, t) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (p == "Asr") accent.copy(alpha = 0.25f) else Color.Transparent, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(p, fontSize = 7.sp, color = if (p == "Asr") textPrimary else textMuted, fontWeight = if (p == "Asr") FontWeight.Bold else FontWeight.Normal)
                                    Text(t, fontSize = 7.sp, color = if (p == "Asr") textPrimary else textMuted)
                                }
                            }
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = false)
                    }

                    LockOverlayStyle.TYPE_WALLAH -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("Asr", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text(
                                "Confirm before Allah that you have prayed.",
                                fontSize = 8.sp,
                                textAlign = TextAlign.Center,
                                color = textMuted,
                                lineHeight = 10.sp
                            )
                            Text("W A L L A H", fontSize = 12.sp, letterSpacing = 2.sp, color = textMuted, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(1.dp)
                                    .background(textMuted.copy(alpha = 0.5f))
                            )
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = true, onlySnooze = true)
                    }

                    LockOverlayStyle.PLEDGE_RING -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Asr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .border(5.dp, accent.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("العصر", fontFamily = arabicFont, fontSize = 12.sp, color = textPrimary)
                                    Text("Hold to confirm", fontSize = 6.sp, color = textMuted)
                                }
                            }
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = true, onlySnooze = true)
                    }

                    LockOverlayStyle.QURAN_VERSE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("VERSE FOR TODAY", fontSize = 6.sp, color = gold, fontWeight = FontWeight.Bold)
                            Text("وَلَا تَهِنُوا وَلَا تَحْزَنُوا", fontFamily = arabicFont, fontSize = 11.sp, textAlign = TextAlign.Center, color = textPrimary)
                            Text("Quran 3:139", fontSize = 7.sp, color = textMuted)
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = false)
                    }

                    LockOverlayStyle.ISLAMIC_QUIZ -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("Seerah", fontSize = 7.sp, color = gold)
                            Text("Where was the Prophet born?", fontSize = 8.sp, color = textPrimary, textAlign = TextAlign.Center, lineHeight = 10.sp)
                            listOf("A  Makkah", "B  Madinah", "C  Ta'if").forEach { opt ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(textPrimary.copy(alpha = 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(opt, fontSize = 7.sp, color = textPrimary)
                                }
                            }
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = false)
                    }

                    LockOverlayStyle.DUA_FOR_TODAY -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("DU'A FOR TODAY", fontSize = 6.sp, color = gold, fontWeight = FontWeight.Bold)
                            Text("رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ", fontFamily = arabicFont, fontSize = 11.sp, textAlign = TextAlign.Center, color = textPrimary)
                            Text("My Lord, make me...", fontSize = 7.sp, color = textMuted, fontStyle = FontStyle.Italic)
                        }
                        MiniButtonsPreview(accent, textMuted, showSnooze = false)
                    }
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected lock style",
                    tint = accent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(20.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                )
            }

            if (showExpandPreview) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                        .border(1.dp, accent.copy(alpha = 0.4f), CircleShape)
                        .clickable(onClick = onPreview)
                        .testTag("preview_lock_style_${style.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Preview ${style.label}",
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Text(
            text = style.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MiniButtonsPreview(
    accent: Color,
    muted: Color,
    showSnooze: Boolean,
    onlySnooze: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (!onlySnooze) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text("I've Prayed", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        if (showSnooze) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(muted.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("Remind Me Later", fontSize = 6.5.sp, color = muted)
            }
        }
    }
}
