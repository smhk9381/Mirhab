package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.AccentOverride
import com.example.data.model.AppThemePreset
import com.example.data.model.SurfaceFinishMode
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalMihrabVisualStyle
import com.example.ui.theme.MihrabVisualStyle
import com.example.ui.theme.buildMihrabVisualStyle
import com.example.ui.theme.mihrabBackdrop
import com.example.ui.theme.mihrabGlassCard
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioSection(
    preferences: UserPreferences,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSetDarkModeOverride: (Boolean?) -> Unit,
    onSetSurfaceFinishMode: (SurfaceFinishMode) -> Unit,
    onSetAccentOverride: (AccentOverride) -> Unit,
    onSetGradientIntensity: (Float) -> Unit,
    onSetCardCornerRadiusDp: (Float) -> Unit
) {
    val activeStyle = LocalMihrabVisualStyle.current
    val activePreset = activeStyle.preset
    val activeFinish = runCatching { SurfaceFinishMode.valueOf(preferences.surfaceFinishMode) }
        .getOrDefault(SurfaceFinishMode.THEME_DEFAULT)
    val activeAccent = runCatching { AccentOverride.valueOf(preferences.accentOverride) }
        .getOrDefault(AccentOverride.THEME_DEFAULT)
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = preferences.darkModeOverride ?: (activePreset == AppThemePreset.MIDNIGHT_SLATE || systemDark)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .mihrabGlassCard(activeStyle, cornerDp = activeStyle.cardCornerDp.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Studio Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Theme Studio",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = "Theme & Atmosphere Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${activePreset.label} • ${activeStyle.effectiveFinish.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (activeFinish != SurfaceFinishMode.THEME_DEFAULT ||
                activeAccent != AccentOverride.THEME_DEFAULT ||
                preferences.gradientIntensity != 0.72f ||
                preferences.cardCornerRadiusDp != 22f
            ) {
                TextButton(
                    onClick = {
                        onSetSurfaceFinishMode(SurfaceFinishMode.THEME_DEFAULT)
                        onSetAccentOverride(AccentOverride.THEME_DEFAULT)
                        onSetGradientIntensity(0.72f)
                        onSetCardCornerRadiusDp(22f)
                    },
                    modifier = Modifier.testTag("theme_reset_defaults_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }

        // 1. Live Interactive Mini-Preview
        LiveThemeMiniPreview(style = activeStyle)

        // 2. Curated Palette Gallery (8 themes in crisp 2-column grid)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Color Palettes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${AppThemePreset.entries.size} curated themes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val rows = AppThemePreset.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { preset ->
                            val selected = preset == activePreset
                            val previewDark = when {
                                preferences.darkModeOverride != null -> preferences.darkModeOverride
                                preset == AppThemePreset.MIDNIGHT_SLATE -> true
                                else -> systemDark
                            }
                            val cardStyle = buildMihrabVisualStyle(
                                preset = preset,
                                darkTheme = previewDark,
                                finishMode = SurfaceFinishMode.THEME_DEFAULT,
                                accentOverride = activeAccent,
                                gradientIntensity = preferences.gradientIntensity,
                                cardCornerDp = preferences.cardCornerRadiusDp
                            )
                            PaletteGalleryCard(
                                preset = preset,
                                previewStyle = cardStyle,
                                selected = selected,
                                onClick = { onSelectTheme(preset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3. Brightness Mode
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Brightness", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = preferences.darkModeOverride == null,
                    onClick = { onSetDarkModeOverride(null) },
                    leadingIcon = { Icon(Icons.Rounded.BrightnessAuto, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("System") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = preferences.darkModeOverride == false,
                    onClick = { onSetDarkModeOverride(false) },
                    leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Light") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = preferences.darkModeOverride == true,
                    onClick = { onSetDarkModeOverride(true) },
                    leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Dark") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Surface Finish (Auto / Solid / Gradient / Frosted Glass)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Surface Finish", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = activeFinish.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SurfaceFinishMode.entries.forEach { mode ->
                    val icon = when (mode) {
                        SurfaceFinishMode.THEME_DEFAULT -> Icons.Rounded.AutoAwesome
                        SurfaceFinishMode.SOLID_SANCTUARY -> Icons.Rounded.Layers
                        SurfaceFinishMode.SOFT_GRADIENT -> Icons.Rounded.Gradient
                        SurfaceFinishMode.FROSTED_GLASS -> Icons.Rounded.BlurOn
                    }
                    FilterChip(
                        selected = activeFinish == mode,
                        onClick = { onSetSurfaceFinishMode(mode) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("surface_finish_${mode.name.lowercase()}")
                    )
                }
            }
        }

        // 5. Accent Color Override Swatches
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Accent Highlight", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccentOverride.entries.forEach { accent ->
                    val isSelected = activeAccent == accent
                    val dotColor = accent.colorHex?.let { Color(it) }
                        ?: activeStyle.previewSwatchColors.first()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSetAccentOverride(accent) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("accent_override_${accent.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (accent == AccentOverride.THEME_DEFAULT) {
                                        Brush.sweepGradient(activeStyle.previewSwatchColors)
                                    } else {
                                        Brush.linearGradient(listOf(dotColor, dotColor.copy(alpha = 0.78f)))
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected accent",
                                    tint = if (effectiveDark || accent != AccentOverride.THEME_DEFAULT) Color.White else Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = accent.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 6. Gradient Glow & Card Roundness Sliders
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Gradient Glow Intensity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${(preferences.gradientIntensity * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = preferences.gradientIntensity.coerceIn(0f, 1f),
                onValueChange = onSetGradientIntensity,
                valueRange = 0f..1f,
                modifier = Modifier.testTag("gradient_intensity_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Card Corner Roundness", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${preferences.cardCornerRadiusDp.roundToInt()} dp",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = preferences.cardCornerRadiusDp.coerceIn(10f, 30f),
                onValueChange = onSetCardCornerRadiusDp,
                valueRange = 10f..30f,
                modifier = Modifier.testTag("corner_radius_slider")
            )
        }
    }
}

@Composable
private fun LiveThemeMiniPreview(style: MihrabVisualStyle) {
    val arabicFont = LocalArabicFontFamily.current
    val corner = style.cardCornerDp.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .mihrabBackdrop(style)
            .border(
                width = 1.dp,
                color = style.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(corner)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = style.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            tint = style.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "12 Streak • ${style.effectiveFinish.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = style.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .mihrabGlassCard(style, cornerDp = corner, highlighted = false)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Asr Prayer • 3:42 PM",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = style.colorScheme.onSurface
                        )
                        Text(
                            text = "Next sanctuary pause in 24m",
                            style = MaterialTheme.typography.bodySmall,
                            color = style.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "العَصْر",
                        fontFamily = arabicFont,
                        style = MaterialTheme.typography.titleMedium,
                        color = style.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape((style.cardCornerDp * 0.6f).dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    style.colorScheme.primary,
                                    style.colorScheme.secondary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "I Prayed (+1 Garden Tree)",
                        style = MaterialTheme.typography.labelMedium,
                        color = style.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteGalleryCard(
    preset: AppThemePreset,
    previewStyle: MihrabVisualStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderWidth by animateDpAsState(if (selected) 2.2.dp else 1.dp, animationSpec = tween(160), label = "paletteBorder")
    val borderColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else previewStyle.colorScheme.outline.copy(alpha = 0.45f),
        animationSpec = tween(160),
        label = "paletteBorderColor"
    )
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(previewStyle.colorScheme.surface)
            .border(borderWidth, borderColor, cardShape)
            .clickable(onClick = onClick)
            .testTag("theme_preset_${preset.name.lowercase()}")
    ) {
        // Multi-stop gradient & optional frosted glass preview banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .background(Brush.linearGradient(previewStyle.backdropGradientColors))
                .padding(10.dp)
        ) {
            // Miniature floating glass pane inside header
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = 56.dp, height = 30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (preset.isGlassDefault) previewStyle.glassSurfaceColor
                        else previewStyle.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (preset.isGlassDefault) 0.5f else 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
            )

            Row(
                modifier = Modifier.align(Alignment.TopStart),
                horizontalArrangement = Arrangement.spacedBy((-5).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                previewStyle.previewSwatchColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                    )
                }
            }

            Surface(
                modifier = Modifier.align(Alignment.BottomStart),
                shape = RoundedCornerShape(50),
                color = previewStyle.colorScheme.surface.copy(alpha = 0.84f)
            ) {
                Text(
                    text = preset.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = previewStyle.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Active theme",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .background(previewStyle.colorScheme.surface, CircleShape)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = preset.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = previewStyle.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = previewStyle.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
