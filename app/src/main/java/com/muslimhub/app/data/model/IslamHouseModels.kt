package com.muslimhub.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class IslamHouseType(val apiPath: String) {
    BOOKS("books"),
    ARTICLES("articles"),
    AUDIOS("audios")
}

@Serializable
data class IslamHouseAuthor(
    val id: Long = 0L,
    @SerialName("source_id") val sourceId: Long? = null,
    val title: String? = null,
    val type: String? = null,
    val kind: String? = null,
    val description: String? = null,
    @SerialName("api_url") val apiUrl: String? = null
)

@Serializable
data class IslamHouseAttachment(
    val order: Int = 0,
    val size: String? = null,
    @SerialName("extension_type") val extensionType: String? = null,
    val description: String? = null,
    val url: String? = null
)

@Serializable
data class IslamHouseItem(
    val id: Long = 0L,
    val title: String = "",
    val type: String = "",
    val description: String? = null,
    @SerialName("full_description") val fullDescription: String? = null,
    val image: String? = null,
    @SerialName("num_attachments") val numAttachments: Int = 0,
    @SerialName("api_url") val apiUrl: String? = null,
    @SerialName("prepared_by") val preparedBy: List<IslamHouseAuthor> = emptyList(),
    val attachments: List<IslamHouseAttachment> = emptyList()
) {
    fun authorNames(): String = preparedBy
        .filter { it.kind.equals("author", ignoreCase = true) || it.kind.isNullOrBlank() }
        .mapNotNull { it.title?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
        .joinToString(", ")

    fun translatorNames(): String = preparedBy
        .filter { it.kind.equals("translator", ignoreCase = true) }
        .mapNotNull { it.title?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
        .joinToString(", ")

    fun publisherNames(): String = preparedBy
        .filter { it.kind.equals("publisher", ignoreCase = true) }
        .mapNotNull { it.title?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
        .joinToString(", ")

    fun webPageUrl(langCode: String): String {
        val safeLang = if (langCode.equals("ar", ignoreCase = true)) "ar" else "en"
        val safeType = when (type.lowercase()) {
            "books", "articles", "audios", "fatwa", "videos" -> type.lowercase()
            else -> "books"
        }
        return "https://islamhouse.com/$safeLang/$safeType/$id/"
    }

    fun effectiveDescription(): String? =
        fullDescription?.trim()?.takeIf(String::isNotEmpty)
            ?: description?.trim()?.takeIf(String::isNotEmpty)
}

@Serializable
data class IslamHouseLinks(
    val next: String? = null,
    val prev: String? = null,
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("pages_number") val pagesNumber: Int = 1,
    @SerialName("total_items") val totalItems: Int = 0
)

@Serializable
data class IslamHouseListResponse(
    val data: List<IslamHouseItem> = emptyList(),
    val links: IslamHouseLinks? = null
)
