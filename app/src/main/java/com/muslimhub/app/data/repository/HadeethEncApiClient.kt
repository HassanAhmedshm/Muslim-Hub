package com.muslimhub.app.data.repository

import com.muslimhub.app.data.model.HadeethEncListEntry
import com.muslimhub.app.data.model.HadeethEncListResponse
import com.muslimhub.app.data.model.HadeethEncOneResponse
import com.muslimhub.app.data.model.HadithItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class HadeethEncApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()

    suspend fun listByCategory(
        categoryId: String,
        languageCode: String,
        page: Int = 1,
        perPage: Int = 20
    ): Result<Pair<List<HadeethEncListEntry>, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val url =
                "https://hadeethenc.com/api/v1/hadeeths/list/?language=$languageCode&category_id=$categoryId&page=$page&per_page=$perPage"
            val body = executeGet(url)
            parseListResponse(body, page)
        }
    }

    suspend fun search(
        query: String,
        languageCode: String,
        page: Int = 1,
        perPage: Int = 20
    ): Result<Pair<List<HadeethEncListEntry>, Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url =
                "https://hadeethenc.com/api/v1/hadeeths/search/?phrase=$encoded&language=$languageCode&page=$page&per_page=$perPage"
            val body = executeGet(url)
            parseSearchResponse(body, page)
        }
    }

    suspend fun fetchBilingualDetail(
        hadithId: String,
        categoryIdFallback: String = "5"
    ): Result<HadithItem> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val enDeferred = async {
                    val body = executeGet("https://hadeethenc.com/api/v1/hadeeths/one/?language=en&id=$hadithId")
                    parseOneResponse(body)
                }
                val arDeferred = async {
                    runCatching {
                        val body = executeGet("https://hadeethenc.com/api/v1/hadeeths/one/?language=ar&id=$hadithId")
                        parseOneResponse(body)
                    }.getOrNull()
                }
                val en = enDeferred.await()
                val ar = arDeferred.await()
                val arabicText = ar?.hadeeth.orEmpty().ifBlank { en.hadeethAr.orEmpty() }
                val englishTrans = en.hadeeth.orEmpty()
                HadithItem(
                    id = hadithId,
                    categoryId = categoryIdFallback,
                    titleEn = en.title.orEmpty(),
                    titleAr = ar?.title.orEmpty().ifBlank { en.title.orEmpty() },
                    arabicText = arabicText,
                    englishTranslation = englishTrans,
                    explanationEn = en.explanation.orEmpty(),
                    explanationAr = ar?.explanation.orEmpty().ifBlank { en.explanationAr.orEmpty() },
                    benefitsEn = en.hints.orEmpty(),
                    benefitsAr = ar?.hints?.takeIf { it.isNotEmpty() } ?: en.hintsAr.orEmpty(),
                    attributionEn = en.attribution.orEmpty(),
                    attributionAr = ar?.attribution.orEmpty().ifBlank { en.attributionAr.orEmpty() },
                    gradeEn = en.grade.orEmpty(),
                    gradeAr = ar?.grade.orEmpty().ifBlank { en.gradeAr.orEmpty() },
                    referenceAr = ar?.reference.orEmpty(),
                    isShort = englishTrans.length <= 280
                )
            }
        }
    }

    private fun executeGet(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MuslimHubAndroid/1.0")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                error("HTTP ${resp.code} from HadeethEnc")
            }
            return resp.body?.string() ?: error("Empty response from HadeethEnc")
        }
    }

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

        fun parseListResponse(body: String, fallbackPage: Int): Pair<List<HadeethEncListEntry>, Int> {
            val parsed = json.decodeFromString<HadeethEncListResponse>(body)
            val lastPage = parsed.meta?.lastPageInt(fallbackPage) ?: fallbackPage
            return parsed.data to lastPage
        }

        fun parseSearchResponse(body: String, fallbackPage: Int): Pair<List<HadeethEncListEntry>, Int> {
            val trimmed = body.trimStart()
            return if (trimmed.startsWith("[")) {
                val list = json.decodeFromString<List<HadeethEncListEntry>>(trimmed)
                list to fallbackPage
            } else {
                parseListResponse(trimmed, fallbackPage)
            }
        }

        fun parseOneResponse(body: String): HadeethEncOneResponse =
            json.decodeFromString<HadeethEncOneResponse>(body)
    }
}
