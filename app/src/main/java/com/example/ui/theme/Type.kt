package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ArabicFontOption
import com.example.data.model.UiFontOption

val CormorantFontFamily = FontFamily(Font(R.font.cormorant_garamond, FontWeight.Normal))
val PlusJakartaFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val OutfitFontFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val InterFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))

val AmiriFontFamily = FontFamily(Font(R.font.amiri, FontWeight.Normal))
val ScheherazadeFontFamily = FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal))
val NotoNaskhFontFamily = FontFamily(Font(R.font.noto_naskh_arabic, FontWeight.Normal))

fun arabicFontFamilyFor(option: ArabicFontOption): FontFamily = when (option) {
    ArabicFontOption.AMIRI -> AmiriFontFamily
    ArabicFontOption.SCHEHERAZADE -> ScheherazadeFontFamily
    ArabicFontOption.NOTO_NASKH -> NotoNaskhFontFamily
}

fun typographyFor(option: UiFontOption): Typography {
    val displayFamily = when (option) {
        UiFontOption.CLASSIC_SERIF -> CormorantFontFamily
        UiFontOption.MODERN_SANS -> OutfitFontFamily
        UiFontOption.SOFT_GEOMETRIC -> PlusJakartaFontFamily
    }
    val bodyFamily = when (option) {
        UiFontOption.CLASSIC_SERIF -> PlusJakartaFontFamily
        UiFontOption.MODERN_SANS -> InterFontFamily
        UiFontOption.SOFT_GEOMETRIC -> PlusJakartaFontFamily
    }
    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            lineHeight = 40.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 36.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 25.sp,
            lineHeight = 31.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 21.sp,
            lineHeight = 27.sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 25.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 23.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}
