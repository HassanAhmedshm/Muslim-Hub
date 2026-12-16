package com.muslimhub.app.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.muslimhub.app.R
import com.muslimhub.app.data.model.ArabicFontType
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.model.QuranFontType

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val AmiriQuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

val UthmanicHafsFontFamily = FontFamily(
    Font(R.font.uthmanic_hafs, FontWeight.Normal)
)

val ScheherazadeFontFamily = FontFamily(
    Font(R.font.scheherazade_regular, FontWeight.Normal),
    Font(R.font.scheherazade_bold, FontWeight.Bold)
)

val LateefFontFamily = FontFamily(
    Font(R.font.lateef_regular, FontWeight.Normal),
    Font(R.font.lateef_bold, FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

fun arabicFontFamily(type: ArabicFontType): FontFamily = when (type) {
    ArabicFontType.AMIRI -> AmiriFontFamily
    ArabicFontType.SCHEHERAZADE -> ScheherazadeFontFamily
    ArabicFontType.LATEEF -> LateefFontFamily
    ArabicFontType.TAJAWAL -> TajawalFontFamily
}

fun quranFontFamily(type: QuranFontType): FontFamily = when (type) {
    QuranFontType.UTHMANIC_HAFS -> UthmanicHafsFontFamily
    QuranFontType.AMIRI_QURAN -> AmiriQuranFontFamily
    QuranFontType.SCHEHERAZADE -> ScheherazadeFontFamily
    QuranFontType.LATEEF -> LateefFontFamily
    QuranFontType.TAJAWAL -> TajawalFontFamily
}

fun quranFontFromArabic(type: ArabicFontType): QuranFontType = when (type) {
    ArabicFontType.AMIRI -> QuranFontType.AMIRI_QURAN
    ArabicFontType.SCHEHERAZADE -> QuranFontType.SCHEHERAZADE
    ArabicFontType.LATEEF -> QuranFontType.LATEEF
    ArabicFontType.TAJAWAL -> QuranFontType.TAJAWAL
}

fun buildMuslimHubTypography(
    scale: Float = 1.0f,
    boldText: Boolean = false
): Typography {
    val s = scale.coerceIn(FontBounds.MIN_UI_FONT_SCALE, FontBounds.MAX_UI_FONT_SCALE)
    fun w(defaultWeight: FontWeight): FontWeight =
        if (boldText) FontWeight.Bold else defaultWeight

    return Typography(
        displaySmall = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32 * s).sp,
            lineHeight = (40 * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24 * s).sp,
            lineHeight = (32 * s).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (20 * s).sp,
            lineHeight = (28 * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (18 * s).sp,
            lineHeight = (26 * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (16 * s).sp,
            lineHeight = (24 * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (14 * s).sp,
            lineHeight = (20 * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (16 * s).sp,
            lineHeight = (24 * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (14 * s).sp,
            lineHeight = (21 * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (12 * s).sp,
            lineHeight = (18 * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (14 * s).sp,
            lineHeight = (20 * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (12 * s).sp,
            lineHeight = (17 * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = TajawalFontFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (11 * s).sp,
            lineHeight = (15 * s).sp
        )
    )
}
