package com.muslimhub.app.data.model

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

object FontBounds {
    const val MIN_ARABIC_FONT_SP = 16
    const val MAX_ARABIC_FONT_SP = 72
    const val MIN_QURAN_FONT_SP = 18
    const val MAX_QURAN_FONT_SP = 88
    const val MIN_UI_FONT_SCALE = 0.85f
    const val MAX_UI_FONT_SCALE = 2.0f

    fun uiFontScalePercent(scale: Float): Int =
        (scale.coerceIn(MIN_UI_FONT_SCALE, MAX_UI_FONT_SCALE) * 100f).roundToInt()

    fun stepArabicFontSize(current: Int, increase: Boolean): Int {
        val clamped = current.coerceIn(MIN_ARABIC_FONT_SP, MAX_ARABIC_FONT_SP)
        val next = if (increase) {
            if (clamped >= 40) clamped + 4 else clamped + 2
        } else {
            if (clamped > 40) clamped - 4 else clamped - 2
        }
        return next.coerceIn(MIN_ARABIC_FONT_SP, MAX_ARABIC_FONT_SP)
    }

    fun stepQuranFontSize(current: Int, increase: Boolean): Int {
        val clamped = current.coerceIn(MIN_QURAN_FONT_SP, MAX_QURAN_FONT_SP)
        val next = if (increase) clamped + 4 else clamped - 4
        return next.coerceIn(MIN_QURAN_FONT_SP, MAX_QURAN_FONT_SP)
    }

    fun stepUiFontScale(current: Float, increase: Boolean): Float {
        val pct = uiFontScalePercent(current)
        val nextPct = if (increase) {
            (((pct / 10) + 1) * 10).coerceAtMost(200)
        } else {
            if (pct <= 90) {
                85
            } else if (pct % 10 == 0) {
                (pct - 10).coerceAtLeast(85)
            } else {
                ((pct / 10) * 10).coerceAtLeast(85)
            }
        }
        return (nextPct / 100f).coerceIn(MIN_UI_FONT_SCALE, MAX_UI_FONT_SCALE)
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ARABIC
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class ArabicFontType(
    val key: String,
    val titleEn: String,
    val titleAr: String
) {
    AMIRI("amiri", "Amiri (Classic Naskh)", "أميري (نسخ كلاسيكي)"),
    SCHEHERAZADE("scheherazade", "Scheherazade New (Clear)", "شهرزاد (واضح ومريح)"),
    LATEEF("lateef", "Lateef (Calligraphic)", "لطيف (خط رشيق)"),
    TAJAWAL("tajawal", "Tajawal (Modern Clean)", "تجوّل (حديث وبسيط)");

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn

    companion object {
        fun fromKey(key: String?): ArabicFontType =
            entries.firstOrNull { it.key == key } ?: AMIRI
    }
}

enum class QuranFontType(
    val key: String,
    val titleEn: String,
    val titleAr: String
) {
    UTHMANIC_HAFS("uthmanic_hafs", "Uthmanic Hafs (Madinah Mushaf)", "خط مصحف المدينة (حفص العثماني)"),
    AMIRI_QURAN("amiri_quran", "Amiri Quran", "أميري قرآن"),
    SCHEHERAZADE("scheherazade", "Scheherazade New", "شهرزاد الجديد"),
    LATEEF("lateef", "Lateef", "خط لطيف"),
    TAJAWAL("tajawal", "Tajawal Sans", "تجوّل");

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn

    companion object {
        fun fromKey(key: String?): QuranFontType =
            entries.firstOrNull { it.key == key } ?: UTHMANIC_HAFS
    }
}

enum class ControlStyle(
    val key: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String
) {
    WORDS(
        "words",
        "Clear Labels",
        "كلمات واضحة",
        "Show clear readable labels alongside icons",
        "إظهار أسماء الأزرار بالكلمات لسهولة القراءة"
    ),
    ICONS(
        "icons",
        "Compact Icons",
        "أيقونات مختصرة",
        "Clean icon-focused controls for smaller screens",
        "أزرار مختصرة بالرموز لتوفير المساحة"
    );

    companion object {
        fun fromKey(key: String?): ControlStyle =
            entries.firstOrNull { it.key == key } ?: WORDS
    }
}

enum class CalcMethodOption(
    val key: String,
    val titleEn: String,
    val titleAr: String
) {
    EGYPTIAN("egyptian", "Egyptian General Authority", "الهيئة المصرية العامة للمساحة"),
    UMM_AL_QURA("makkah", "Umm al-Qura (Makkah)", "أم القرى (مكة المكرمة)"),
    MUSLIM_WORLD_LEAGUE("mwl", "Muslim World League", "رابطة العالم الإسلامي"),
    NORTH_AMERICA("isna", "ISNA (North America)", "الجمعية الإسلامية لأمريكا الشمالية"),
    KARACHI("karachi", "Univ. of Islamic Sciences, Karachi", "جامعة العلوم الإسلامية بكراتشي"),
    DUBAI("dubai", "Dubai / UAE", "دبي / الإمارات"),
    QATAR("qatar", "Qatar", "قطر"),
    KUWAIT("kuwait", "Kuwait", "الكويت"),
    SINGAPORE("singapore", "Singapore / MUIS", "سنغافورة"),
    TURKEY("turkey", "Turkey (Diyanet)", "تركيا (الشؤون الدينية)"),
    MOONSIGHTING("moonsighting", "Moonsighting Committee", "لجنة تحري الهلال"),
    TEHRAN("tehran", "Tehran (Inst. of Geophysics)", "طهران");

    companion object {
        fun fromKey(key: String?): CalcMethodOption =
            entries.firstOrNull { it.key == key } ?: UMM_AL_QURA
    }
}

enum class MadhabOption(val key: String, val titleEn: String, val titleAr: String) {
    SHAFI("shafi", "Shafi'i / Maliki / Hanbali (Standard)", "الشافعي / المالكي / الحنبلي (الجمهور)"),
    HANAFI("hanafi", "Hanafi (Later Asr)", "الحنفي (تأخير العصر)");

    companion object {
        fun fromKey(key: String?): MadhabOption =
            entries.firstOrNull { it.key == key } ?: SHAFI
    }
}

enum class HighLatitudeOption(val key: String, val titleEn: String, val titleAr: String) {
    MIDDLE_OF_THE_NIGHT("middle", "Middle of the Night", "منتصف الليل"),
    SEVENTH_OF_THE_NIGHT("seventh", "One-Seventh of the Night", "سبع الليل"),
    TWILIGHT_ANGLE("twilight", "Twilight Angle", "زاوية الشفق");

    companion object {
        fun fromKey(key: String?): HighLatitudeOption =
            entries.firstOrNull { it.key == key } ?: MIDDLE_OF_THE_NIGHT
    }
}

enum class DhikrFrequency(
    val key: String,
    val intervalMinutes: Long,
    val titleEn: String,
    val titleAr: String
) {
    MIN_15("15m", 15, "Every 15 minutes", "كل ١٥ دقيقة"),
    MIN_30("30m", 30, "Every 30 minutes", "كل ٣٠ دقيقة"),
    HOUR_1("1h", 60, "Every 1 hour", "كل ساعة"),
    HOUR_2("2h", 120, "Every 2 hours", "كل ساعتين"),
    HOUR_3("3h", 180, "Every 3 hours", "كل ٣ ساعات"),
    HOUR_4("4h", 240, "Every 4 hours", "كل ٤ ساعات"),
    HOUR_6("6h", 360, "Every 6 hours", "كل ٦ ساعات"),
    TWICE_DAILY("12h", 720, "Twice daily (12 hours)", "مرتين يومياً (كل ١٢ ساعة)");

    companion object {
        fun fromKey(key: String?): DhikrFrequency =
            entries.firstOrNull { it.key == key } ?: HOUR_2
    }
}

@Serializable
data class AdhanOption(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val muezzinEn: String,
    val muezzinAr: String,
    val locationEn: String,
    val locationAr: String,
    val category: String = "OTHER",
    val fileName: String = "",
    val sizeBytes: Long = 0L,
    val isFajrSpecial: Boolean = false,
    val isShortTone: Boolean = false,
    val bundledRawName: String? = null
)

@Serializable
data class AdhanCatalogPayload(
    val version: Int = 1,
    val adhans: List<AdhanOption> = emptyList()
)

@Serializable
data class CityLocation(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val countryEn: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethod: String
)

data class UserSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    // General Arabic & UI Typography
    val arabicFontSizeSp: Int = 22,
    val arabicFontBold: Boolean = false,
    val arabicFontType: ArabicFontType = ArabicFontType.AMIRI,
    val uiFontScale: Float = 1.0f,
    val uiFontBold: Boolean = false,
    val controlStyle: ControlStyle = ControlStyle.WORDS,
    // Dedicated Quran-in-Azkhar Settings (inspired by Noor: Minimalist Quran)
    val useCustomQuranSettingsInAzkar: Boolean = true,
    val quranFontType: QuranFontType = QuranFontType.UTHMANIC_HAFS,
    val quranFontSizeSp: Int = 28,
    val quranFontBold: Boolean = false,
    val quranTajweedColored: Boolean = false,
    val lightQuranCardsInDarkMode: Boolean = false,
    val showMushafFrame: Boolean = true,
    // Location & Prayer Calculation
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val cityEn: String = "Makkah",
    val cityAr: String = "مكة المكرمة",
    val countryEn: String = "Saudi Arabia",
    val countryAr: String = "السعودية",
    val isLocationConfigured: Boolean = false,
    val calcMethod: CalcMethodOption = CalcMethodOption.UMM_AL_QURA,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val highLatitude: HighLatitudeOption = HighLatitudeOption.MIDDLE_OF_THE_NIGHT,
    val fajrOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,
    // Prayer Reminders & Adhan
    val prayerRemindersEnabled: Boolean = true,
    val fajrReminderEnabled: Boolean = true,
    val dhuhrReminderEnabled: Boolean = true,
    val asrReminderEnabled: Boolean = true,
    val maghribReminderEnabled: Boolean = true,
    val ishaReminderEnabled: Boolean = true,
    val prePrayerMinutes: Int = 0,
    // Off by default; the user turns it on after completing location setup.
    val adhanEnabled: Boolean = false,
    val selectedAdhanId: String = "makkah",
    val selectedFajrAdhanId: String = "fajr_makkah",
    val useFajrAdhan: Boolean = true,
    // Dhikr Reminders
    val dhikrRemindersEnabled: Boolean = true,
    val dhikrFrequency: DhikrFrequency = DhikrFrequency.HOUR_2,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 6,
    // Azkhar & Tasbih reading options
    val showTransliteration: Boolean = true,
    val showTranslationInAzkar: Boolean = true,
    val tasbihHapticEnabled: Boolean = true
) {
    fun isPrayerEnabled(prayer: PrayerType): Boolean = when (prayer) {
        PrayerType.FAJR -> fajrReminderEnabled
        PrayerType.SUNRISE -> false
        PrayerType.DHUHR -> dhuhrReminderEnabled
        PrayerType.ASR -> asrReminderEnabled
        PrayerType.MAGHRIB -> maghribReminderEnabled
        PrayerType.ISHA -> ishaReminderEnabled
    }

    fun cityDisplayName(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) cityAr else cityEn

    fun fullLocationDisplayName(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) {
            if (countryAr.isNotBlank()) "$cityAr، $countryAr" else cityAr
        } else {
            if (countryEn.isNotBlank()) "$cityEn, $countryEn" else cityEn
        }
}
