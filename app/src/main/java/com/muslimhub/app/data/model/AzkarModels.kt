package com.muslimhub.app.data.model

import kotlinx.serialization.Serializable

enum class AzkarGroup(
    val key: String,
    val titleEn: String,
    val titleAr: String
) {
    ALL("ALL", "All Chapters", "جميع الأبواب"),
    DUA("DUA", "Du'as", "الأدعية"),
    DAILY("DAILY", "Daily", "اليومية"),
    PRAYER("PRAYER", "Prayer & Mosque", "الصلاة والمسجد"),
    SLEEP_HOME("SLEEP_HOME", "Sleep & Home", "النوم والمنزل"),
    FOOD_FASTING("FOOD_FASTING", "Food & Fasting", "الطعام والصيام"),
    PROTECTION("PROTECTION", "Protection & Relief", "الحماية والكرب"),
    TRAVEL_NATURE("TRAVEL_NATURE", "Travel & Nature", "السفر والطبيعة"),
    SOCIAL("SOCIAL", "Social & Etiquette", "الآداب والمعاملات"),
    HAJJ("HAJJ", "Hajj & Umrah", "الحج والعمرة");

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn

    companion object {
        fun fromKey(key: String?): AzkarGroup =
            entries.firstOrNull { it.key == key } ?: SOCIAL
    }
}

@Serializable
data class QuranPassage(
    val labelEn: String = "",
    val labelAr: String = "",
    val uthmanicText: String = "",
    val tajweedSpans: String = ""
)

@Serializable
data class AzkarItem(
    val id: Int,
    val arabic: String,
    val transliteration: String = "",
    val translation: String = "",
    val repeat: Int = 1,
    val hasQuran: Boolean = false,
    val quranPassages: List<QuranPassage> = emptyList(),
    val sourceEn: String = "",
    val sourceAr: String = ""
) {
    fun localizedSource(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) sourceAr.ifBlank { sourceEn } else sourceEn.ifBlank { sourceAr }
}

@Serializable
data class AzkarCategory(
    val id: Int,
    val titleAr: String,
    val titleEn: String,
    val group: String = "SOCIAL",
    val tradition: String = "",
    val featured: Boolean = false,
    val items: List<AzkarItem> = emptyList()
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn

    fun azkarGroup(): AzkarGroup = AzkarGroup.fromKey(group)
}

@Serializable
data class AzkarDatabase(
    val categories: List<AzkarCategory> = emptyList()
)

data class ShortDhikrItem(
    val id: Int,
    val arabic: String,
    val translationEn: String,
    val repeat: Int
)
