package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MihrabApplication
import com.example.data.local.AzkaarEntity
import com.example.data.local.UserPreferences
import com.example.data.model.WidgetThemeStyle
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.MihrabTheme
import kotlinx.coroutines.launch

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED)
        }

        val app = application as MihrabApplication
        val prefsRepo = app.container.preferencesRepository
        val azkaarFlow = app.container.salahRepository.allAzkaar

        setContent {
            val prefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
            val azkaarList by azkaarFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val scope = rememberCoroutineScope()

            MihrabTheme(preferences = prefs) {
                WidgetStudioScreen(
                    preferences = prefs,
                    azkaarList = azkaarList,
                    isSystemWidgetConfigure = appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID,
                    onSelectTheme = { style ->
                        scope.launch {
                            prefsRepo.setWidgetThemeStyle(style)
                            MihrabWidgetUpdater.updateAllWidgets(this@WidgetConfigActivity)
                        }
                    },
                    onUpdateDisplayOptions = { hijri, arabic, streak, translit ->
                        scope.launch {
                            prefsRepo.setWidgetDisplayOptions(hijri, arabic, streak, translit)
                            MihrabWidgetUpdater.updateAllWidgets(this@WidgetConfigActivity)
                        }
                    },
                    onSelectZikr = { azkaarId ->
                        scope.launch {
                            prefsRepo.setSelectedWidgetZikrId(azkaarId)
                            MihrabWidgetUpdater.updateAllWidgets(this@WidgetConfigActivity)
                        }
                    },
                    onDone = {
                        scope.launch {
                            MihrabWidgetUpdater.updateAllWidgets(this@WidgetConfigActivity)
                            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                setResult(RESULT_OK, resultValue)
                            }
                            finish()
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WidgetStudioScreen(
    preferences: UserPreferences,
    azkaarList: List<AzkaarEntity>,
    isSystemWidgetConfigure: Boolean,
    onSelectTheme: (WidgetThemeStyle) -> Unit,
    onUpdateDisplayOptions: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSelectZikr: (Long) -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val arabicFont = LocalArabicFontFamily.current
    val activeStyle = runCatching { WidgetThemeStyle.valueOf(preferences.widgetThemeStyle) }
        .getOrDefault(WidgetThemeStyle.SANCTUARY_EMERALD)

    val selectedZikr = azkaarList.firstOrNull { it.id == preferences.selectedWidgetZikrId }
        ?: azkaarList.firstOrNull { it.isFavorite }
        ?: azkaarList.firstOrNull()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isSystemWidgetConfigure) "Customize Widget" else "Home Screen Widgets",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = onDone,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("widget_studio_apply_button")
                    ) {
                        Text(if (isSystemWidgetConfigure) "Apply" else "Done")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "intro") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "Resizable Sanctuary Widgets",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pin any widget below, then drag its handles on your Home Screen to resize from compact 2×2 to full 4×3+.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // 1. Addable Widgets Gallery
            item(key = "gallery_header") {
                Text(
                    text = "Available Widgets",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item(key = "gallery_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WidgetPinCard(
                        title = "All Prayer Times",
                        subtitle = "Next Salah countdown, Fajr–Isha times, Hijri date & 1-tap I Prayed logging.",
                        sizes = "Resizable 2×2, 4×2, 4×3+",
                        icon = Icons.Rounded.Schedule,
                        style = activeStyle,
                        onPin = {
                            pinWidget(context, PrayerTimesWidgetReceiver::class.java) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                    WidgetPinCard(
                        title = "Zikr & Tasbih Counter",
                        subtitle = "Active: ${selectedZikr?.title ?: "SubhanAllah"} • Tap +1, +10, Reset, or Next Zikr right on Home Screen.",
                        sizes = "Resizable 2×2, 4×2, 4×3",
                        icon = Icons.Rounded.AutoAwesome,
                        style = activeStyle,
                        onPin = {
                            pinWidget(context, ZikrCounterWidgetReceiver::class.java) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                    WidgetPinCard(
                        title = "Salah Streak & Garden",
                        subtitle = "Live Salah streak, Sanctuary Garden tier, trees & flowers count, and daily prayer dots.",
                        sizes = "Resizable 2×2, 4×2, 4×3",
                        icon = Icons.Rounded.LocalFlorist,
                        style = activeStyle,
                        onPin = {
                            pinWidget(context, GardenStreakWidgetReceiver::class.java) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                    WidgetPinCard(
                        title = "Daily Ayah & Good Deeds",
                        subtitle = "Daily Quran verse with Arabic + interactive Good Deeds checklist that grows your garden.",
                        sizes = "Resizable 4×2, 4×3+",
                        icon = Icons.Rounded.MenuBook,
                        style = activeStyle,
                        onPin = {
                            pinWidget(context, DailyAyahDeedsWidgetReceiver::class.java) { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                }
            }

            // 2. Widget Color Theme
            item(key = "theme_section") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Widget Theme Style",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WidgetThemeStyle.entries.forEach { style ->
                                val selected = activeStyle == style
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTheme(style) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(previewColorForStyle(style))
                                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                        )
                                    },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Display Toggles
            item(key = "options_section") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Widget Content Options",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        WidgetOptionSwitch(
                            label = "Show Hijri Date",
                            checked = preferences.widgetShowHijriDate,
                            onCheckedChange = {
                                onUpdateDisplayOptions(
                                    it,
                                    preferences.widgetShowArabicNames,
                                    preferences.widgetShowStreakBadge,
                                    preferences.widgetShowZikrTransliteration
                                )
                            }
                        )
                        WidgetOptionSwitch(
                            label = "Show Arabic Prayer Names",
                            checked = preferences.widgetShowArabicNames,
                            onCheckedChange = {
                                onUpdateDisplayOptions(
                                    preferences.widgetShowHijriDate,
                                    it,
                                    preferences.widgetShowStreakBadge,
                                    preferences.widgetShowZikrTransliteration
                                )
                            }
                        )
                        WidgetOptionSwitch(
                            label = "Show Streak & Progress Badge",
                            checked = preferences.widgetShowStreakBadge,
                            onCheckedChange = {
                                onUpdateDisplayOptions(
                                    preferences.widgetShowHijriDate,
                                    preferences.widgetShowArabicNames,
                                    it,
                                    preferences.widgetShowZikrTransliteration
                                )
                            }
                        )
                        WidgetOptionSwitch(
                            label = "Show Zikr Transliteration",
                            checked = preferences.widgetShowZikrTransliteration,
                            onCheckedChange = {
                                onUpdateDisplayOptions(
                                    preferences.widgetShowHijriDate,
                                    preferences.widgetShowArabicNames,
                                    preferences.widgetShowStreakBadge,
                                    it
                                )
                            }
                        )
                    }
                }
            }

            // 4. Select Zikr for Zikr Counter Widget
            item(key = "zikr_picker_header") {
                Text(
                    text = "Selected Zikr for Counter Widget",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(azkaarList, key = { it.id }) { azkaar ->
                val isSelected = selectedZikr?.id == azkaar.id
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    label = "zikrPickBg"
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectZikr(azkaar.id) }
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    color = bg
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${azkaar.title} • Goal ${azkaar.dailyTarget}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = azkaar.arabicText,
                                fontFamily = arabicFont,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun WidgetPinCard(
    title: String,
    subtitle: String,
    sizes: String,
    icon: ImageVector,
    style: WidgetThemeStyle,
    onPin: () -> Unit
) {
    val swatchBg = previewColorForStyle(style)
    val swatchFg = if (style == WidgetThemeStyle.WARM_IVORY || style == WidgetThemeStyle.DYNAMIC_SYSTEM) {
        Color(0xFF0F5132)
    } else {
        Color(0xFFFAF6EE)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(swatchBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = swatchFg)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = sizes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onPin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add to Home Screen")
            }
        }
    }
}

@Composable
private fun WidgetOptionSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun previewColorForStyle(style: WidgetThemeStyle): Color = when (style) {
    WidgetThemeStyle.SANCTUARY_EMERALD -> Color(0xFF0E4D34)
    WidgetThemeStyle.WARM_IVORY -> Color(0xFFFAF5EA)
    WidgetThemeStyle.MIDNIGHT_GOLD -> Color(0xFF101920)
    WidgetThemeStyle.DYNAMIC_SYSTEM -> Color(0xFFDCEAE0)
}

private fun pinWidget(
    context: Context,
    receiverClass: Class<*>,
    onMessage: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val awm = AppWidgetManager.getInstance(context)
        if (awm.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(context, receiverClass)
            val requested = runCatching { awm.requestPinAppWidget(provider, null, null) }.getOrDefault(false)
            if (requested) {
                onMessage("Follow the Home Screen prompt to place & resize the widget.")
            } else {
                onMessage("Long-press your Home Screen → Widgets → Mihrab to add this widget.")
            }
            return
        }
    }
    onMessage("Long-press your Home Screen → Widgets → Mihrab to add & resize this widget.")
}
