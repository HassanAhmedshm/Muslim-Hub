package com.muslimhub.app.data.repository

import com.muslimhub.app.data.model.IslamHouseItem
import com.muslimhub.app.data.model.IslamHouseListResponse
import com.muslimhub.app.data.model.IslamHouseType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class IslamHouseApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()

    suspend fun listItems(
        type: IslamHouseType,
        languageCode: String,
        page: Int = 1,
        limit: Int = 20
    ): Result<IslamHouseListResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val lang = normalizeLang(languageCode)
            val url =
                "$BASE_URL/${type.apiPath}/$lang/$lang/$page/$limit/json"
            val body = executeGet(url)
            parseListResponse(body)
        }
    }

    suspend fun fetchItemDetail(
        itemId: Long,
        languageCode: String
    ): Result<IslamHouseItem> = withContext(Dispatchers.IO) {
        runCatching {
            val lang = normalizeLang(languageCode)
            val url = "$BASE_URL/get-item/$itemId/$lang/json"
            val body = executeGet(url)
            parseItemDetail(body)
        }
    }

    private fun executeGet(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MuslimHubAndroid/1.1")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                error("HTTP ${resp.code} from IslamHouse")
            }
            return resp.body?.string() ?: error("Empty response from IslamHouse")
        }
    }

    companion object {
        private const val BASE_URL = "https://api3.islamhouse.com/v3/paV29H2gm56kvLPy/main"

        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

        private fun normalizeLang(code: String): String =
            if (code.equals("ar", ignoreCase = true)) "ar" else "en"

        fun parseListResponse(body: String): IslamHouseListResponse =
            json.decodeFromString<IslamHouseListResponse>(body)

        fun parseItemDetail(body: String): IslamHouseItem =
            json.decodeFromString<IslamHouseItem>(body)
    }
}
