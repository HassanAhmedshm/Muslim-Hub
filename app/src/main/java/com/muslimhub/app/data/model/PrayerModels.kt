package com.muslimhub.app.data.model

import java.time.LocalDate

enum class PrayerType(
    val key: String,
    val nameEn: String,
    val nameAr: String,
    val isObligatory: Boolean = true
) {
    FAJR("fajr", "Fajr", "الفجر", true),
    SUNRISE("sunrise", "Sunrise", "الشروق", false),
    DHUHR("dhuhr", "Dhuhr", "الظهر", true),
    ASR("asr", "Asr", "العصر", true),
    MAGHRIB("maghrib", "Maghrib", "المغرب", true),
    ISHA("isha", "Isha", "العشاء", true);

    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) nameAr else nameEn

    companion object {
        fun fromKey(key: String?): PrayerType =
            entries.firstOrNull { it.key == key } ?: FAJR
    }
}

data class PrayerItem(
    val type: PrayerType,
    val timeMillis: Long,
    val isNext: Boolean = false,
    val isCurrent: Boolean = false
)

data class DailyPrayerSchedule(
    val date: LocalDate,
    val hijriDateEn: String,
    val hijriDateAr: String,
    val items: List<PrayerItem>,
    val currentPrayer: PrayerType?,
    val nextPrayer: PrayerType,
    val nextPrayerTimeMillis: Long,
    val previousPrayerTimeMillis: Long
) {
    fun hijriDisplay(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) hijriDateAr else hijriDateEn
}
