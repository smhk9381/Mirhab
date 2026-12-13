package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.AccentOverride
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontOption
import com.example.data.model.SurfaceFinishMode
import com.example.data.model.UiFontOption

val LocalArabicFontFamily = staticCompositionLocalOf<FontFamily> { AmiriFontFamily }
val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.EMERALD_SANCTUARY }
val LocalMihrabVisualStyle = staticCompositionLocalOf {
    buildMihrabVisualStyle(
        preset = AppThemePreset.EMERALD_SANCTUARY,
        darkTheme = false,
        finishMode = SurfaceFinishMode.THEME_DEFAULT,
        accentOverride = AccentOverride.THEME_DEFAULT,
        gradientIntensity = 0.72f,
        cardCornerDp = 22f
    )
}

@Composable
fun MihrabTheme(
    preferences: UserPreferences = UserPreferences(),
    content: @Composable () -> Unit
) {
    val preset = runCatching { AppThemePreset.valueOf(preferences.themePreset) }
        .getOrDefault(AppThemePreset.EMERALD_SANCTUARY)

    val useDarkTheme = when {
        preferences.darkModeOverride != null -> preferences.darkModeOverride
        preset == AppThemePreset.MIDNIGHT_SLATE -> true
        else -> isSystemInDarkTheme()
    }

    val finishMode = runCatching { SurfaceFinishMode.valueOf(preferences.surfaceFinishMode) }
        .getOrDefault(SurfaceFinishMode.THEME_DEFAULT)
    val accentOverride = runCatching { AccentOverride.valueOf(preferences.accentOverride) }
        .getOrDefault(AccentOverride.THEME_DEFAULT)
    val uiFont = runCatching { UiFontOption.valueOf(preferences.uiFont) }
        .getOrDefault(UiFontOption.CLASSIC_SERIF)
    val arabicFont = runCatching { ArabicFontOption.valueOf(preferences.arabicFont) }
        .getOrDefault(ArabicFontOption.AMIRI)

    val visualStyle = remember(
        preset,
        useDarkTheme,
        finishMode,
        accentOverride,
        preferences.gradientIntensity,
        preferences.cardCornerRadiusDp
    ) {
        buildMihrabVisualStyle(
            preset = preset,
            darkTheme = useDarkTheme,
            finishMode = finishMode,
            accentOverride = accentOverride,
            gradientIntensity = preferences.gradientIntensity,
            cardCornerDp = preferences.cardCornerRadiusDp
        )
    }

    val baseRadius = visualStyle.cardCornerDp
    val dynamicShapes = remember(baseRadius) {
        Shapes(
            extraSmall = RoundedCornerShape((baseRadius * 0.36f).coerceAtLeast(6f).dp),
            small = RoundedCornerShape((baseRadius * 0.55f).coerceAtLeast(8f).dp),
            medium = RoundedCornerShape((baseRadius * 0.85f).coerceAtLeast(10f).dp),
            large = RoundedCornerShape(baseRadius.dp),
            extraLarge = RoundedCornerShape((baseRadius + 6f).coerceAtMost(34f).dp)
        )
    }

    val typography = typographyFor(uiFont)
    val arabicFamily = arabicFontFamilyFor(arabicFont)

    CompositionLocalProvider(
        LocalArabicFontFamily provides arabicFamily,
        LocalAppThemePreset provides preset,
        LocalMihrabVisualStyle provides visualStyle
    ) {
        MaterialTheme(
            colorScheme = visualStyle.colorScheme,
            typography = typography,
            shapes = dynamicShapes,
            content = content
        )
    }
}

fun Modifier.mihrabBackdrop(style: MihrabVisualStyle): Modifier =
    this.drawBehind {
        drawRect(
            brush = Brush.verticalGradient(colors = style.backdropGradientColors)
        )
        if (style.isGradient && style.gradientIntensity > 0.04f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.ambientGlowColor, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.maxDimension * 0.62f
                ),
                radius = size.maxDimension * 0.62f,
                center = Offset(size.width * 0.85f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.colorScheme.tertiary.copy(alpha = 0.09f * style.gradientIntensity),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.88f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.88f)
            )
        }
    }

fun Modifier.mihrabGlassCard(
    style: MihrabVisualStyle,
    cornerDp: Dp = style.cardCornerDp.dp,
    highlighted: Boolean = false
): Modifier {
    val shape: Shape = RoundedCornerShape(cornerDp)
    val bgModifier = when (style.effectiveFinish) {
        SurfaceFinishMode.FROSTED_GLASS -> Modifier.background(
            brush = Brush.linearGradient(
                colors = if (highlighted) {
                    listOf(
                        style.colorScheme.primaryContainer.copy(alpha = if (style.isDark) 0.58f else 0.72f),
                        style.glassSurfaceColor
                    )
                } else {
                    listOf(
                        style.glassSurfaceColor,
                        style.glassSurfaceColor.copy(alpha = (style.glassSurfaceColor.alpha - 0.12f).coerceAtLeast(0.35f))
                    )
                }
            ),
            shape = shape
        )
        SurfaceFinishMode.SOFT_GRADIENT -> Modifier.background(
            brush = Brush.linearGradient(
                colors = if (highlighted) {
                    listOf(
                        style.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        style.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    )
                } else {
                    style.cardGradientColors
                }
            ),
            shape = shape
        )
        else -> Modifier.background(
            color = if (highlighted) style.colorScheme.primaryContainer else style.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = shape
        )
    }

    val borderModifier = when {
        style.isGlass -> Modifier.border(
            width = if (highlighted) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(style.glassBorderColors),
            shape = shape
        )
        highlighted -> Modifier.border(
            width = 1.5.dp,
            color = style.colorScheme.primary.copy(alpha = 0.45f),
            shape = shape
        )
        else -> Modifier.border(
            width = 1.dp,
            color = style.colorScheme.outline.copy(alpha = 0.30f),
            shape = shape
        )
    }

    return this
        .clip(shape)
        .then(bgModifier)
        .then(borderModifier)
}
