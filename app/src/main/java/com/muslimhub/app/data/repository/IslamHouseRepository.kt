package com.muslimhub.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muslimhub.app.data.model.IslamHouseItem
import com.muslimhub.app.data.model.IslamHouseListResponse
import com.muslimhub.app.data.model.IslamHouseType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.islamHouseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "muslim_hub_islamhouse"
)

class IslamHouseRepository(
    private val context: Context,
    private val apiClient: IslamHouseApiClient = IslamHouseApiClient()
) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val cacheRootDir: File
        get() = File(context.filesDir, "islamhouse_cache")

    private fun listCacheFile(type: IslamHouseType, languageCode: String): File {
        val lang = if (languageCode.equals("ar", ignoreCase = true)) "ar" else "en"
        return File(cacheRootDir, "list_${type.apiPath}_$lang.json")
    }

    private fun itemCacheFile(itemId: Long, languageCode: String): File {
        val lang = if (languageCode.equals("ar", ignoreCase = true)) "ar" else "en"
        return File(File(cacheRootDir, "items"), "item_${itemId}_$lang.json")
    }

    val bookmarkedItemsFlow: Flow<Map<Long, IslamHouseItem>> =
        context.islamHouseDataStore.data.map { prefs ->
            val raw = prefs[KEY_BOOKMARKS_JSON] ?: return@map emptyMap()
            runCatching {
                json.decodeFromString<Map<Long, IslamHouseItem>>(raw)
            }.getOrDefault(emptyMap())
        }

    suspend fun fetchList(
        type: IslamHouseType,
        languageCode: String,
        page: Int = 1,
        limit: Int = 20
    ): Result<IslamHouseListResponse> {
        val result = apiClient.listItems(type, languageCode, page, limit)
        result.getOrNull()?.let { response ->
            if (page == 1 && response.data.isNotEmpty()) {
                writeCachedList(type, languageCode, response.data)
            }
        }
        return result
    }

    suspend fun getCachedList(
        type: IslamHouseType,
        languageCode: String
    ): List<IslamHouseItem> = withContext(Dispatchers.IO) {
        val file = listCacheFile(type, languageCode)
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            json.decodeFromString<List<IslamHouseItem>>(file.readText())
        }.getOrDefault(emptyList())
    }

    private suspend fun writeCachedList(
        type: IslamHouseType,
        languageCode: String,
        items: List<IslamHouseItem>
    ) = withContext(Dispatchers.IO) {
        runCatching {
            cacheRootDir.mkdirs()
            listCacheFile(type, languageCode).writeText(json.encodeToString(items))
        }
    }

    suspend fun fetchItemDetail(
        itemId: Long,
        languageCode: String
    ): Result<IslamHouseItem> {
        val result = apiClient.fetchItemDetail(itemId, languageCode)
        result.getOrNull()?.let { item ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(cacheRootDir, "items")
                    dir.mkdirs()
                    itemCacheFile(itemId, languageCode).writeText(json.encodeToString(item))
                }
            }
        }
        if (result.isFailure) {
            val cached = withContext(Dispatchers.IO) {
                val file = itemCacheFile(itemId, languageCode)
                if (!file.exists()) null
                else runCatching { json.decodeFromString<IslamHouseItem>(file.readText()) }.getOrNull()
            }
            if (cached != null) return Result.success(cached)
        }
        return result
    }

    suspend fun toggleBookmark(item: IslamHouseItem) {
        context.islamHouseDataStore.edit { prefs ->
            val current = prefs[KEY_BOOKMARKS_JSON]?.let {
                runCatching { json.decodeFromString<Map<Long, IslamHouseItem>>(it) }.getOrDefault(emptyMap())
            }?.toMutableMap() ?: mutableMapOf()

            if (item.id in current) {
                current.remove(item.id)
            } else {
                current[item.id] = item
            }
            prefs[KEY_BOOKMARKS_JSON] = json.encodeToString(current)
        }
    }

    suspend fun cacheBytes(): Long = withContext(Dispatchers.IO) {
        fun dirSize(file: File): Long {
            if (!file.exists()) return 0L
            if (file.isFile) return file.length()
            return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
        }
        dirSize(cacheRootDir)
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        runCatching { cacheRootDir.deleteRecursively() }
    }

    companion object {
        private val KEY_BOOKMARKS_JSON = stringPreferencesKey("islamhouse_bookmarks_json")
    }
}
