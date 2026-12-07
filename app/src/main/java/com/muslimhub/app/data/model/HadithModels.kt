package com.muslimhub.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class HadithCategory(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val totalCount: Int = 0
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn
}

@Serializable
data class HadithItem(
    val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val englishTranslation: String,
    val explanationEn: String,
    val explanationAr: String,
    val benefitsEn: List<String> = emptyList(),
    val benefitsAr: List<String> = emptyList(),
    val attributionEn: String = "",
    val attributionAr: String = "",
    val gradeEn: String = "",
    val gradeAr: String = "",
    val referenceAr: String = "",
    val isShort: Boolean = false
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC && titleAr.isNotBlank()) titleAr else titleEn

    fun localizedAttribution(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC && attributionAr.isNotBlank()) attributionAr else attributionEn

    fun localizedGrade(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC && gradeAr.isNotBlank()) gradeAr else gradeEn
}

@Serializable
data class HadithDatabase(
    val categories: List<HadithCategory> = emptyList(),
    val hadiths: List<HadithItem> = emptyList()
)

// HadeethEnc API v1 DTOs
@Serializable
data class HadeethEncListResponse(
    val data: List<HadeethEncListEntry> = emptyList(),
    val meta: HadeethEncMeta? = null
)

@Serializable
data class HadeethEncListEntry(
    val id: String,
    val title: String
)

@Serializable
data class HadeethEncMeta(
    @SerialName("current_page") val currentPage: JsonPrimitive? = null,
    @SerialName("last_page") val lastPage: JsonPrimitive? = null,
    @SerialName("total_items") val totalItems: JsonPrimitive? = null
) {
    fun lastPageInt(fallback: Int): Int =
        lastPage?.content?.toIntOrNull() ?: fallback
}

@Serializable
data class HadeethEncOneResponse(
    val id: String? = null,
    val title: String? = null,
    val hadeeth: String? = null,
    val attribution: String? = null,
    val grade: String? = null,
    val explanation: String? = null,
    val hints: List<String>? = null,
    val reference: String? = null,
    @SerialName("hadeeth_ar") val hadeethAr: String? = null,
    @SerialName("explanation_ar") val explanationAr: String? = null,
    @SerialName("hints_ar") val hintsAr: List<String>? = null,
    @SerialName("attribution_ar") val attributionAr: String? = null,
    @SerialName("grade_ar") val gradeAr: String? = null
)
