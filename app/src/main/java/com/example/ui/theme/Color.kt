package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.data.model.AccentOverride
import com.example.data.model.AppThemePreset
import com.example.data.model.SurfaceFinishMode

// 1. Emerald Sanctuary (Signature)
val EmeraldLightScheme = lightColorScheme(
    primary = Color(0xFF0F5132),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8EDE1),
    onPrimaryContainer = Color(0xFF062E1B),
    secondary = Color(0xFF2D6A4F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3EFE8),
    onSecondaryContainer = Color(0xFF143626),
    tertiary = Color(0xFFB8892D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6E9CD),
    onTertiaryContainer = Color(0xFF473106),
    background = Color(0xFFFAF7F0),
    onBackground = Color(0xFF1C2420),
    surface = Color(0xFFFAF7F0),
    onSurface = Color(0xFF1C2420),
    surfaceVariant = Color(0xFFEFE9DD),
    onSurfaceVariant = Color(0xFF536059),
    outline = Color(0xFFD5CEC0),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

val EmeraldDarkScheme = darkColorScheme(
    primary = Color(0xFF7AD2A3),
    onPrimary = Color(0xFF003920),
    primaryContainer = Color(0xFF145338),
    onPrimaryContainer = Color(0xFFB8F0CF),
    secondary = Color(0xFF9ACBB0),
    onSecondary = Color(0xFF143525),
    secondaryContainer = Color(0xFF1E4433),
    onSecondaryContainer = Color(0xFFD2EEDF),
    tertiary = Color(0xFFE8C468),
    onTertiary = Color(0xFF3E2B00),
    tertiaryContainer = Color(0xFF5A400D),
    onTertiaryContainer = Color(0xFFFFE39D),
    background = Color(0xFF0C1511),
    onBackground = Color(0xFFE7EDE9),
    surface = Color(0xFF121E18),
    onSurface = Color(0xFFE7EDE9),
    surfaceVariant = Color(0xFF1D2E26),
    onSurfaceVariant = Color(0xFFA7B7AE),
    outline = Color(0xFF31443A)
)

// 2. Frosted Jade Glass
val FrostedJadeLightScheme = lightColorScheme(
    primary = Color(0xFF0C7C6B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFF2EB),
    onPrimaryContainer = Color(0xFF03352D),
    secondary = Color(0xFF2A7F8A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8EFF2),
    onSecondaryContainer = Color(0xFF0E383E),
    tertiary = Color(0xFFC49234),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF9ECCD),
    onTertiaryContainer = Color(0xFF473105),
    background = Color(0xFFEEF7F5),
    onBackground = Color(0xFF112623),
    surface = Color(0xFFF5FBFA),
    onSurface = Color(0xFF112623),
    surfaceVariant = Color(0xFFDFEFEA),
    onSurfaceVariant = Color(0xFF425E59),
    outline = Color(0xFFB8D4CE)
)

val FrostedJadeDarkScheme = darkColorScheme(
    primary = Color(0xFF5CE2C8),
    onPrimary = Color(0xFF00382E),
    primaryContainer = Color(0xFF0F574A),
    onPrimaryContainer = Color(0xFFB8F9EB),
    secondary = Color(0xFF7FD5E0),
    onSecondary = Color(0xFF04363C),
    secondaryContainer = Color(0xFF164D54),
    onSecondaryContainer = Color(0xFFC7F2F7),
    tertiary = Color(0xFFF2CD7A),
    onTertiary = Color(0xFF402C00),
    tertiaryContainer = Color(0xFF5B4109),
    onTertiaryContainer = Color(0xFFFFEAB5),
    background = Color(0xFF081615),
    onBackground = Color(0xFFE1F3F0),
    surface = Color(0xFF0F211F),
    onSurface = Color(0xFFE1F3F0),
    surfaceVariant = Color(0xFF18302E),
    onSurfaceVariant = Color(0xFF9BC0BA),
    outline = Color(0xFF2B4D49)
)

// 3. Aurora Twilight
val AuroraLightScheme = lightColorScheme(
    primary = Color(0xFF175B8C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5E9FA),
    onPrimaryContainer = Color(0xFF072B47),
    secondary = Color(0xFF1E8473),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4F1EA),
    onSecondaryContainer = Color(0xFF093830),
    tertiary = Color(0xFFBE8D35),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF9EBD0),
    onTertiaryContainer = Color(0xFF432D04),
    background = Color(0xFFF0F5FA),
    onBackground = Color(0xFF13202D),
    surface = Color(0xFFF7FAFD),
    onSurface = Color(0xFF13202D),
    surfaceVariant = Color(0xFFE2ECF4),
    onSurfaceVariant = Color(0xFF4C5F70),
    outline = Color(0xFFC1D2E0)
)

val AuroraDarkScheme = darkColorScheme(
    primary = Color(0xFF77C5FA),
    onPrimary = Color(0xFF053252),
    primaryContainer = Color(0xFF164970),
    onPrimaryContainer = Color(0xFFCBE8FF),
    secondary = Color(0xFF6CE0C7),
    onSecondary = Color(0xFF03382E),
    secondaryContainer = Color(0xFF115245),
    onSecondaryContainer = Color(0xFFBFF8EB),
    tertiary = Color(0xFFF2CC7E),
    onTertiary = Color(0xFF3E2B00),
    tertiaryContainer = Color(0xFF5A400D),
    onTertiaryContainer = Color(0xFFFFE8B5),
    background = Color(0xFF08111D),
    onBackground = Color(0xFFE3EEF8),
    surface = Color(0xFF0F1B2B),
    onSurface = Color(0xFFE3EEF8),
    surfaceVariant = Color(0xFF19293D),
    onSurfaceVariant = Color(0xFF9CB4CA),
    outline = Color(0xFF2D435E)
)

// 4. Madinah Rose Gold
val MadinahRoseLightScheme = lightColorScheme(
    primary = Color(0xFF9C4156),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF9DDE3),
    onPrimaryContainer = Color(0xFF40101D),
    secondary = Color(0xFF7E5A4C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4E4DC),
    onSecondaryContainer = Color(0xFF341E16),
    tertiary = Color(0xFFC29032),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFAECD0),
    onTertiaryContainer = Color(0xFF442E04),
    background = Color(0xFFFCF6F5),
    onBackground = Color(0xFF2A1D1F),
    surface = Color(0xFFFCF7F6),
    onSurface = Color(0xFF2A1D1F),
    surfaceVariant = Color(0xFFF2E6E5),
    onSurfaceVariant = Color(0xFF665154),
    outline = Color(0xFFDECAC9)
)

val MadinahRoseDarkScheme = darkColorScheme(
    primary = Color(0xFFF2A7B7),
    onPrimary = Color(0xFF4F1322),
    primaryContainer = Color(0xFF72293B),
    onPrimaryContainer = Color(0xFFFFD9E1),
    secondary = Color(0xFFDFBCAE),
    onSecondary = Color(0xFF3C231A),
    secondaryContainer = Color(0xFF54392F),
    onSecondaryContainer = Color(0xFFFBE2D8),
    tertiary = Color(0xFFEFC97A),
    onTertiary = Color(0xFF3D2900),
    tertiaryContainer = Color(0xFF5A3E0A),
    onTertiaryContainer = Color(0xFFFFE7B0),
    background = Color(0xFF191114),
    onBackground = Color(0xFFF4E7E8),
    surface = Color(0xFF22171B),
    onSurface = Color(0xFFF4E7E8),
    surfaceVariant = Color(0xFF302126),
    onSurfaceVariant = Color(0xFFC3A9AE),
    outline = Color(0xFF4B373D)
)

// 5. Royal Andalus
val RoyalAndalusLightScheme = lightColorScheme(
    primary = Color(0xFF243E82),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4FA),
    onPrimaryContainer = Color(0xFF0D1E4D),
    secondary = Color(0xFF4B5D8E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5EAF7),
    onSecondaryContainer = Color(0xFF1D294A),
    tertiary = Color(0xFFC99229),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFAECD0),
    onTertiaryContainer = Color(0xFF442F04),
    background = Color(0xFFF6F5FA),
    onBackground = Color(0xFF191C29),
    surface = Color(0xFFFAF9FD),
    onSurface = Color(0xFF191C29),
    surfaceVariant = Color(0xFFE9E7F2),
    onSurfaceVariant = Color(0xFF535568),
    outline = Color(0xFFCBC9DA)
)

val RoyalAndalusDarkScheme = darkColorScheme(
    primary = Color(0xFFA0B9FF),
    onPrimary = Color(0xFF0C2157),
    primaryContainer = Color(0xFF1E3673),
    onPrimaryContainer = Color(0xFFD9E3FF),
    secondary = Color(0xFFB5C3EB),
    onSecondary = Color(0xFF1D2A4D),
    secondaryContainer = Color(0xFF2E3C63),
    onSecondaryContainer = Color(0xFFDDE5FA),
    tertiary = Color(0xFFF0C76E),
    onTertiary = Color(0xFF3E2B00),
    tertiaryContainer = Color(0xFF5B400B),
    onTertiaryContainer = Color(0xFFFFE5AB),
    background = Color(0xFF0D111E),
    onBackground = Color(0xFFE9ECFA),
    surface = Color(0xFF141A2C),
    onSurface = Color(0xFFE9ECFA),
    surfaceVariant = Color(0xFF20273E),
    onSurfaceVariant = Color(0xFFAEB5CE),
    outline = Color(0xFF353E5C)
)

// 6. Desert Oasis
val DesertLightScheme = lightColorScheme(
    primary = Color(0xFF4D6438),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0EAD3),
    onPrimaryContainer = Color(0xFF1E2B13),
    secondary = Color(0xFF8B5E3C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E2D5),
    onSecondaryContainer = Color(0xFF3D220F),
    tertiary = Color(0xFFB65A3A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8DFD6),
    onTertiaryContainer = Color(0xFF4B1D0E),
    background = Color(0xFFFBF5EC),
    onBackground = Color(0xFF2B241C),
    surface = Color(0xFFFBF5EC),
    onSurface = Color(0xFF2B241C),
    surfaceVariant = Color(0xFFF1E6D6),
    onSurfaceVariant = Color(0xFF665A4C),
    outline = Color(0xFFDCCCB7)
)

val DesertDarkScheme = darkColorScheme(
    primary = Color(0xFFB2CC95),
    onPrimary = Color(0xFF233414),
    primaryContainer = Color(0xFF384C26),
    onPrimaryContainer = Color(0xFFDCEBC8),
    secondary = Color(0xFFDDB698),
    onSecondary = Color(0xFF3B220F),
    secondaryContainer = Color(0xFF523520),
    onSecondaryContainer = Color(0xFFF7E0CE),
    tertiary = Color(0xFFEC9B7E),
    onTertiary = Color(0xFF4C1C0C),
    tertiaryContainer = Color(0xFF6B2D18),
    onTertiaryContainer = Color(0xFFFFDBD0),
    background = Color(0xFF1A1611),
    onBackground = Color(0xFFEDE4D8),
    surface = Color(0xFF211C16),
    onSurface = Color(0xFFEDE4D8),
    surfaceVariant = Color(0xFF2F271F),
    onSurfaceVariant = Color(0xFFBBAFA0),
    outline = Color(0xFF4B4034)
)

// 7. Obsidian Gold (Midnight Slate)
val MidnightLightScheme = lightColorScheme(
    primary = Color(0xFF1B3B48),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2E5EC),
    onPrimaryContainer = Color(0xFF0A2029),
    secondary = Color(0xFF385A66),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0ECEF),
    onSecondaryContainer = Color(0xFF162C34),
    tertiary = Color(0xFFC49A2C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8ECCB),
    onTertiaryContainer = Color(0xFF3D2E05),
    background = Color(0xFFF4F6F8),
    onBackground = Color(0xFF141E22),
    surface = Color(0xFFF4F6F8),
    onSurface = Color(0xFF141E22),
    surfaceVariant = Color(0xFFE5EAED),
    onSurfaceVariant = Color(0xFF4E5D64),
    outline = Color(0xFFC8D2D7)
)

val MidnightDarkScheme = darkColorScheme(
    primary = Color(0xFFD4AF37),
    onPrimary = Color(0xFF2B2100),
    primaryContainer = Color(0xFF463708),
    onPrimaryContainer = Color(0xFFFFE594),
    secondary = Color(0xFF7BB3C2),
    onSecondary = Color(0xFF0D2B33),
    secondaryContainer = Color(0xFF1A3F4A),
    onSecondaryContainer = Color(0xFFC5E8F2),
    tertiary = Color(0xFF7AD2A3),
    onTertiary = Color(0xFF07331D),
    tertiaryContainer = Color(0xFF134E32),
    onTertiaryContainer = Color(0xFFBDF0D2),
    background = Color(0xFF0B1317),
    onBackground = Color(0xFFE4ECEF),
    surface = Color(0xFF101A1F),
    onSurface = Color(0xFFE4ECEF),
    surfaceVariant = Color(0xFF1B2930),
    onSurfaceVariant = Color(0xFF9FB0B8),
    outline = Color(0xFF2D3F48)
)

// 8. Pearl Minimal (Minimalist Paper)
val PaperLightScheme = lightColorScheme(
    primary = Color(0xFF24282C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6E8EA),
    onPrimaryContainer = Color(0xFF14171A),
    secondary = Color(0xFF4A6655),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE8E1),
    onSecondaryContainer = Color(0xFF1B2B21),
    tertiary = Color(0xFF9C7A3C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2E8D5),
    onTertiaryContainer = Color(0xFF3A2B0E),
    background = Color(0xFFFCFCFA),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFCFCFA),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFF1F1EC),
    onSurfaceVariant = Color(0xFF5B5E62),
    outline = Color(0xFFDADAD3)
)

val PaperDarkScheme = darkColorScheme(
    primary = Color(0xFFE1E3E6),
    onPrimary = Color(0xFF1C1E21),
    primaryContainer = Color(0xFF32363B),
    onPrimaryContainer = Color(0xFFF1F2F4),
    secondary = Color(0xFF97C0A8),
    onSecondary = Color(0xFF162C20),
    secondaryContainer = Color(0xFF254231),
    onSecondaryContainer = Color(0xFFCDE5D7),
    tertiary = Color(0xFFD9B675),
    onTertiary = Color(0xFF38290A),
    tertiaryContainer = Color(0xFF523E17),
    onTertiaryContainer = Color(0xFFFCE4B8),
    background = Color(0xFF121314),
    onBackground = Color(0xFFE8E9EB),
    surface = Color(0xFF17181A),
    onSurface = Color(0xFFE8E9EB),
    surfaceVariant = Color(0xFF242629),
    onSurfaceVariant = Color(0xFFA7AAAE),
    outline = Color(0xFF3A3D42)
)

data class MihrabVisualStyle(
    val preset: AppThemePreset,
    val isDark: Boolean,
    val effectiveFinish: SurfaceFinishMode,
    val gradientIntensity: Float,
    val cardCornerDp: Float,
    val colorScheme: ColorScheme,
    val backdropGradientColors: List<Color>,
    val ambientGlowColor: Color,
    val cardGradientColors: List<Color>,
    val glassSurfaceColor: Color,
    val glassBorderColors: List<Color>,
    val previewSwatchColors: List<Color>
) {
    val isGlass: Boolean get() = effectiveFinish == SurfaceFinishMode.FROSTED_GLASS
    val isGradient: Boolean get() = effectiveFinish == SurfaceFinishMode.SOFT_GRADIENT || isGlass
}

fun previewSwatchesFor(preset: AppThemePreset): List<Color> = when (preset) {
    AppThemePreset.EMERALD_SANCTUARY -> listOf(Color(0xFF0F5132), Color(0xFFFAF7F0), Color(0xFFB8892D))
    AppThemePreset.FROSTED_JADE_GLASS -> listOf(Color(0xFF0C7C6B), Color(0xFF5CE2C8), Color(0xFFE8F7F4))
    AppThemePreset.AURORA_TWILIGHT -> listOf(Color(0xFF175B8C), Color(0xFF6CE0C7), Color(0xFFF2CC7E))
    AppThemePreset.MADINAH_ROSE -> listOf(Color(0xFF9C4156), Color(0xFFF2A7B7), Color(0xFFC99229))
    AppThemePreset.ROYAL_ANDALUS -> listOf(Color(0xFF243E82), Color(0xFFA0B9FF), Color(0xFFC99229))
    AppThemePreset.DESERT_PARCHMENT -> listOf(Color(0xFF4D6438), Color(0xFFFBF5EC), Color(0xFFB65A3A))
    AppThemePreset.MIDNIGHT_SLATE -> listOf(Color(0xFF0B1317), Color(0xFFD4AF37), Color(0xFF7BB3C2))
    AppThemePreset.MINIMAL_PAPER -> listOf(Color(0xFF24282C), Color(0xFFFCFCFA), Color(0xFF9C7A3C))
}

fun baseColorSchemeFor(preset: AppThemePreset, darkTheme: Boolean): ColorScheme = when (preset) {
    AppThemePreset.EMERALD_SANCTUARY -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
    AppThemePreset.FROSTED_JADE_GLASS -> if (darkTheme) FrostedJadeDarkScheme else FrostedJadeLightScheme
    AppThemePreset.AURORA_TWILIGHT -> if (darkTheme) AuroraDarkScheme else AuroraLightScheme
    AppThemePreset.MADINAH_ROSE -> if (darkTheme) MadinahRoseDarkScheme else MadinahRoseLightScheme
    AppThemePreset.ROYAL_ANDALUS -> if (darkTheme) RoyalAndalusDarkScheme else RoyalAndalusLightScheme
    AppThemePreset.DESERT_PARCHMENT -> if (darkTheme) DesertDarkScheme else DesertLightScheme
    AppThemePreset.MIDNIGHT_SLATE -> if (darkTheme) MidnightDarkScheme else MidnightLightScheme
    AppThemePreset.MINIMAL_PAPER -> if (darkTheme) PaperDarkScheme else PaperLightScheme
}

fun applyAccentOverride(
    base: ColorScheme,
    accentOverride: AccentOverride,
    darkTheme: Boolean
): ColorScheme {
    val hex = accentOverride.colorHex ?: return base
    val rawAccent = Color(hex)
    val primary = if (darkTheme) lerp(rawAccent, Color.White, 0.42f) else rawAccent
    val onPrimary = if (darkTheme) Color(0xFF0E1412) else Color.White
    val container = if (darkTheme) {
        lerp(rawAccent, base.surface, 0.62f)
    } else {
        lerp(rawAccent, Color.White, 0.80f)
    }
    val onContainer = if (darkTheme) {
        lerp(rawAccent, Color.White, 0.78f)
    } else {
        lerp(rawAccent, Color.Black, 0.58f)
    }
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = onContainer
    )
}

fun buildMihrabVisualStyle(
    preset: AppThemePreset,
    darkTheme: Boolean,
    finishMode: SurfaceFinishMode,
    accentOverride: AccentOverride,
    gradientIntensity: Float,
    cardCornerDp: Float
): MihrabVisualStyle {
    val baseScheme = baseColorSchemeFor(preset, darkTheme)
    val scheme = applyAccentOverride(baseScheme, accentOverride, darkTheme)
    val effectiveFinish = when (finishMode) {
        SurfaceFinishMode.THEME_DEFAULT ->
            if (preset.isGlassDefault) SurfaceFinishMode.FROSTED_GLASS else SurfaceFinishMode.SOFT_GRADIENT
        else -> finishMode
    }
    val intensity = gradientIntensity.coerceIn(0f, 1f)
    val swatches = previewSwatchesFor(preset)

    val backdropColors = if (effectiveFinish == SurfaceFinishMode.SOLID_SANCTUARY || intensity <= 0.03f) {
        listOf(scheme.background, scheme.background, scheme.background)
    } else {
        val topTint = lerp(
            scheme.background,
            scheme.primaryContainer,
            (if (darkTheme) 0.42f else 0.52f) * intensity
        )
        val midTint = scheme.background
        val bottomTint = lerp(
            scheme.background,
            scheme.tertiaryContainer,
            (if (darkTheme) 0.24f else 0.34f) * intensity
        )
        listOf(topTint, midTint, bottomTint)
    }

    val cardGrad = if (effectiveFinish == SurfaceFinishMode.SOLID_SANCTUARY) {
        listOf(scheme.surfaceVariant, scheme.surfaceVariant)
    } else {
        listOf(
            lerp(scheme.surface, scheme.primaryContainer, (if (darkTheme) 0.34f else 0.40f) * intensity),
            lerp(scheme.surface, scheme.secondaryContainer, (if (darkTheme) 0.22f else 0.25f) * intensity)
        )
    }

    val glassSurface = if (darkTheme) {
        lerp(scheme.surface, scheme.primary, 0.08f).copy(alpha = 0.64f)
    } else {
        Color.White.copy(alpha = 0.66f)
    }

    val glassBorders = if (darkTheme) {
        listOf(
            Color.White.copy(alpha = 0.24f),
            scheme.primary.copy(alpha = 0.26f),
            Color.White.copy(alpha = 0.06f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.88f),
            scheme.primary.copy(alpha = 0.22f),
            scheme.outline.copy(alpha = 0.28f)
        )
    }

    return MihrabVisualStyle(
        preset = preset,
        isDark = darkTheme,
        effectiveFinish = effectiveFinish,
        gradientIntensity = intensity,
        cardCornerDp = cardCornerDp.coerceIn(10f, 30f),
        colorScheme = scheme,
        backdropGradientColors = backdropColors,
        ambientGlowColor = scheme.primary.copy(alpha = (if (darkTheme) 0.22f else 0.14f) * intensity),
        cardGradientColors = cardGrad,
        glassSurfaceColor = glassSurface,
        glassBorderColors = glassBorders,
        previewSwatchColors = swatches
    )
}
