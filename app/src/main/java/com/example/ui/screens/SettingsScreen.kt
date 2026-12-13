package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.UserPreferences
import com.example.data.model.AccentOverride
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontOption
import com.example.data.model.AsrMadhab
import com.example.data.model.CalculationMethod
import com.example.data.model.SurfaceFinishMode
import com.example.data.model.UiFontOption
import com.example.data.model.WidgetThemeStyle
import com.example.data.remote.LocalWorshipStatsSnapshot
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalMihrabVisualStyle
import com.example.ui.theme.mihrabGlassCard
import com.example.viewmodel.PendingRestoreState
import com.example.widget.WidgetConfigActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class CityPreset(val name: String, val lat: Double, val lon: Double)

private val popularCities = listOf(
    CityPreset("Makkah", 21.4225, 39.8262),
    CityPreset("Madinah", 24.4672, 39.6111),
    CityPreset("London", 51.5074, -0.1278),
    CityPreset("New York", 40.7128, -74.0060),
    CityPreset("Toronto", 43.6532, -79.3832),
    CityPreset("Dubai", 25.2048, 55.2708),
    CityPreset("Istanbul", 41.0082, 28.9784),
    CityPreset("Karachi", 24.8607, 67.0011),
    CityPreset("Jakarta", -6.2088, 106.8456),
    CityPreset("Kuala Lumpur", 3.1390, 101.6869)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    pendingRestore: PendingRestoreState?,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSetDarkModeOverride: (Boolean?) -> Unit,
    onSetSurfaceFinishMode: (SurfaceFinishMode) -> Unit,
    onSetAccentOverride: (AccentOverride) -> Unit,
    onSetGradientIntensity: (Float) -> Unit,
    onSetCardCornerRadiusDp: (Float) -> Unit,
    onSelectUiFont: (UiFontOption) -> Unit,
    onSelectArabicFont: (ArabicFontOption) -> Unit,
    onSetFontSizes: (Float, Float) -> Unit,
    onDetectLocation: () -> Unit,
    onSetManualCity: (Double, Double, String) -> Unit,
    onSelectCalcMethod: (CalculationMethod) -> Unit,
    onSelectAsrMadhab: (AsrMadhab) -> Unit,
    onSetNotifications: (Boolean, Int) -> Unit,
    onExportBackupUri: (Uri) -> Unit,
    onPreviewImportUri: (Uri) -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestore: () -> Unit,
    localStatsSnapshot: LocalWorshipStatsSnapshot,
    onSaveCircleDisplayName: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val arabicFont = LocalArabicFontFamily.current
    val visualStyle = LocalMihrabVisualStyle.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackupUri(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPreviewImportUri(uri)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Community & Family Circles
        item(key = "community_family_card") {
            CommunityFamilySettingsCard(
                circleDisplayName = preferences.circleDisplayName,
                localStatsBase = localStatsSnapshot,
                onSaveDisplayName = onSaveCircleDisplayName,
                onShowMessage = onShowMessage
            )
        }

        // 1. Home Screen Widgets Studio
        item {
            val widgetStyle = runCatching { WidgetThemeStyle.valueOf(preferences.widgetThemeStyle) }
                .getOrDefault(WidgetThemeStyle.SANCTUARY_EMERALD)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .mihrabGlassCard(visualStyle, highlighted = true)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = "Home Screen Widgets",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Home Screen Widgets",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "4 resizable widgets • Style: ${widgetStyle.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Text(
                        text = "Customize themes, pick your active Zikr counter, toggle Hijri/Arabic details, and pin All Prayer Times, Zikr Counter, Streak & Garden, or Daily Ayah widgets.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            context.startActivity(Intent(context, WidgetConfigActivity::class.java))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_widget_studio_button")
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Customize & Add Widgets")
                    }
                }
            }
        }

        // 1. Redesigned Theme & Atmosphere Studio
        item(key = "theme_studio_section") {
            ThemeStudioSection(
                preferences = preferences,
                onSelectTheme = onSelectTheme,
                onSetDarkModeOverride = onSetDarkModeOverride,
                onSetSurfaceFinishMode = onSetSurfaceFinishMode,
                onSetAccentOverride = onSetAccentOverride,
                onSetGradientIntensity = onSetGradientIntensity,
                onSetCardCornerRadiusDp = onSetCardCornerRadiusDp
            )
        }

        // 2. Fonts & Typography Personalization
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .mihrabGlassCard(visualStyle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Typography & Fonts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("UI Font Pairing", style = MaterialTheme.typography.labelLarge)
                    UiFontOption.entries.forEach { fontOpt ->
                        FilterChip(
                            selected = preferences.uiFont == fontOpt.name,
                            onClick = { onSelectUiFont(fontOpt) },
                            label = { Text(fontOpt.label) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Arabic Quran Script Font", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArabicFontOption.entries.forEach { aOpt ->
                            FilterChip(
                                selected = preferences.arabicFont == aOpt.name,
                                onClick = { onSelectArabicFont(aOpt) },
                                label = { Text(aOpt.label) }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = arabicFont,
                            style = TextStyle(fontSize = preferences.arabicFontSizeSp.sp),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }

                    Text("Arabic Size: ${preferences.arabicFontSizeSp.toInt()}sp")
                    Slider(
                        value = preferences.arabicFontSizeSp,
                        onValueChange = { onSetFontSizes(it, preferences.translationFontSizeSp) },
                        valueRange = 20f..42f
                    )
                }
            }
        }

        // 3. Location & Prayer Calculation Settings
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .mihrabGlassCard(visualStyle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Location & Prayer Calculation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Current: ${preferences.cityName} (${"%.2f".format(preferences.latitude)}, ${"%.2f".format(preferences.longitude)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onDetectLocation()
                            else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Detect My Location")
                    }

                    Text("Or Pick a City", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        popularCities.forEach { city ->
                            FilterChip(
                                selected = preferences.cityName.startsWith(city.name),
                                onClick = { onSetManualCity(city.lat, city.lon, city.name) },
                                label = { Text(city.name) }
                            )
                        }
                    }

                    Text("Calculation Method", style = MaterialTheme.typography.labelLarge)
                    CalculationMethod.entries.forEach { method ->
                        FilterChip(
                            selected = preferences.calculationMethod == method.name,
                            onClick = { onSelectCalcMethod(method) },
                            label = { Text(method.label) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text("Asr Juristic Method", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AsrMadhab.entries.forEach { madhab ->
                            FilterChip(
                                selected = preferences.asrMadhab == madhab.name,
                                onClick = { onSelectAsrMadhab(madhab) },
                                label = { Text(madhab.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Salah Reminders Enabled")
                        Switch(
                            checked = preferences.notificationsEnabled,
                            onCheckedChange = { onSetNotifications(it, preferences.reminderMinutesBefore) }
                        )
                    }
                    Text("Reminder Lead Time: ${preferences.reminderMinutesBefore} min before Adhan")
                    Slider(
                        value = preferences.reminderMinutesBefore.toFloat(),
                        onValueChange = { onSetNotifications(preferences.notificationsEnabled, it.toInt()) },
                        valueRange = 0f..30f
                    )
                }
            }
        }

        // 4. Local Backup & Restore (One-Tap JSON)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .mihrabGlassCard(visualStyle, highlighted = true)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Local JSON Backup & Restore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "All Salah logs, streaks, Digital Garden plants, good deeds, Zikr counts, Quran bookmarks/notes, and settings stay 100% on your device. Export anytime to a portable JSON file.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportLauncher.launch("mihrab_backup_$stamp.json")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button")
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_backup_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import JSON")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (pendingRestore != null) {
        val s = pendingRestore.summary
        val dateStr = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(s.exportedAtMillis))
        AlertDialog(
            onDismissRequest = onDismissRestore,
            title = { Text("Restore Mihrab Backup?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Exported: $dateStr")
                    Text("• ${s.salahLogCount} Salah logs")
                    Text("• ${s.gardenItemCount} Digital Garden trees & flowers")
                    Text("• ${s.habitLogCount} Good Deed logs")
                    Text("• ${s.zikrLogCount} Zikr counter logs")
                    Text("• ${s.bookmarkCount} Quran bookmarks & ${s.noteCount} notes")
                    Text(
                        "Restoring will replace your current local records with this backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = onConfirmRestore) { Text("Restore Now") }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestore) { Text("Cancel") }
            }
        )
    }
}
