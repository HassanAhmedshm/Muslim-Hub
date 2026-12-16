package com.muslimhub.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muslimhub.app.data.model.HadeethEncListEntry
import com.muslimhub.app.data.model.HadithCategory
import com.muslimhub.app.data.model.HadithDatabase
import com.muslimhub.app.data.model.HadithItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private val Context.hadithDataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_hub_hadiths")

class HadithRepository(
    private val context: Context,
    private val apiClient: HadeethEncApiClient = HadeethEncApiClient()
) {

    private val json = Json { ignoreUnknownKeys = true }

    private val cacheRootDir: File
        get() = File(context.filesDir, "hadeethenc_cache")

    private val itemsCacheDir: File
        get() = File(cacheRootDir, "items")

    private fun sanitizeKey(raw: String): String =
        raw.replace(Regex("[^A-Za-z0-9_-]"), "_")

    private fun categoryCacheFile(categoryId: String, languageCode: String): File =
        File(cacheRootDir, "cat_${sanitizeKey(categoryId)}_${sanitizeKey(languageCode)}.json")

    private fun itemCacheFile(id: String): File =
        File(itemsCacheDir, "${sanitizeKey(id)}.json")

    @Volatile
    private var cachedDb: HadithDatabase? = null

    private val onlineDetailCache = ConcurrentHashMap<String, HadithItem>()

    val bookmarkIdsFlow: Flow<Set<String>> = context.hadithDataStore.data.map { prefs ->
        prefs[KEY_BOOKMARK_IDS] ?: emptySet()
    }

    val bookmarkedOnlineItemsFlow: Flow<Map<String, HadithItem>> = context.hadithDataStore.data.map { prefs ->
        val raw = prefs[KEY_BOOKMARK_CACHE_JSON] ?: return@map emptyMap()
        runCatching { json.decodeFromString<Map<String, HadithItem>>(raw) }.getOrDefault(emptyMap())
    }

    suspend fun getDatabase(): HadithDatabase {
        cachedDb?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedDb?.let { return@withContext it }
            val text = context.assets.open("hadiths.json").bufferedReader().use { it.readText() }
            val db = json.decodeFromString<HadithDatabase>(text)
            cachedDb = db
            db
        }
    }

    fun getDatabaseSync(): HadithDatabase {
        cachedDb?.let { return it }
        val text = context.assets.open("hadiths.json").bufferedReader().use { it.readText() }
        val db = json.decodeFromString<HadithDatabase>(text)
        cachedDb = db
        return db
    }

    suspend fun getCategories(): List<HadithCategory> = getDatabase().categories

    suspend fun getOfflineHadiths(): List<HadithItem> = getDatabase().hadiths

    suspend fun getHadithById(id: String, categoryIdFallback: String = "5"): Result<HadithItem> {
        val offline = getDatabase().hadiths.firstOrNull { it.id == id }
        if (offline != null) return Result.success(offline)

        onlineDetailCache[id]?.let { return Result.success(it) }

        val diskCached = readCachedItemDetail(id)
        if (diskCached != null) {
            onlineDetailCache[id] = diskCached
            return Result.success(diskCached)
        }

        val bookmarkedCached = bookmarkedOnlineItemsFlow.first()[id]
        if (bookmarkedCached != null) {
            onlineDetailCache[id] = bookmarkedCached
            writeCachedItemDetail(bookmarkedCached)
            return Result.success(bookmarkedCached)
        }

        val fetched = apiClient.fetchBilingualDetail(id, categoryIdFallback)
        fetched.getOrNull()?.let {
            onlineDetailCache[id] = it
            writeCachedItemDetail(it)
        }
        return fetched
    }

    private suspend fun readCachedItemDetail(id: String): HadithItem? = withContext(Dispatchers.IO) {
        val file = itemCacheFile(id)
        if (!file.exists()) return@withContext null
        runCatching { json.decodeFromString<HadithItem>(file.readText()) }.getOrNull()
    }

    private suspend fun writeCachedItemDetail(item: HadithItem) = withContext(Dispatchers.IO) {
        runCatching {
            itemsCacheDir.mkdirs()
            itemCacheFile(item.id).writeText(json.encodeToString(item))
        }
    }

    suspend fun isCategoryCached(categoryId: String, languageCode: String): Boolean =
        withContext(Dispatchers.IO) {
            val file = categoryCacheFile(categoryId, languageCode)
            file.exists() && file.length() > 2L
        }

    suspend fun cachedCategoryCount(categoryId: String, languageCode: String): Int =
        getCachedCategoryEntries(categoryId, languageCode).size

    suspend fun getCachedCategoryEntries(
        categoryId: String,
        languageCode: String
    ): List<HadeethEncListEntry> = withContext(Dispatchers.IO) {
        val file = categoryCacheFile(categoryId, languageCode)
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            json.decodeFromString<List<HadeethEncListEntry>>(file.readText())
        }.getOrDefault(emptyList())
    }

    suspend fun downloadCategoryForOffline(
        categoryId: String,
        languageCode: String,
        maxPages: Int = 3,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val collected = LinkedHashMap<String, HadeethEncListEntry>()
            var page = 1
            var targetPages = maxPages.coerceAtLeast(1)
            while (page <= targetPages) {
                val (entries, lastPage) = apiClient.listByCategory(
                    categoryId = categoryId,
                    languageCode = languageCode,
                    page = page,
                    perPage = 20
                ).getOrThrow()
                if (page == 1) {
                    targetPages = minOf(maxPages.coerceAtLeast(1), lastPage.coerceAtLeast(1))
                }
                entries.forEach { collected[it.id] = it }
                onProgress(page, targetPages)
                if (entries.isEmpty() || page >= lastPage) break
                page++
            }
            val list = collected.values.toList()
            cacheRootDir.mkdirs()
            categoryCacheFile(categoryId, languageCode).writeText(json.encodeToString(list))
            list.size
        }
    }

    suspend fun offlineHadithCacheBytes(): Long = withContext(Dispatchers.IO) {
        fun dirSize(file: File): Long {
            if (!file.exists()) return 0L
            if (file.isFile) return file.length()
            return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
        }
        dirSize(cacheRootDir)
    }

    suspend fun clearOfflineHadithCache() = withContext(Dispatchers.IO) {
        onlineDetailCache.clear()
        runCatching { cacheRootDir.deleteRecursively() }
    }

    suspend fun fetchOnlineCategory(
        categoryId: String,
        languageCode: String,
        page: Int = 1
    ): Result<Pair<List<HadeethEncListEntry>, Int>> =
        apiClient.listByCategory(categoryId, languageCode, page)

    suspend fun searchOnline(
        query: String,
        languageCode: String,
        page: Int = 1
    ): Result<Pair<List<HadeethEncListEntry>, Int>> =
        apiClient.search(query, languageCode, page)

    suspend fun toggleBookmark(item: HadithItem) {
        context.hadithDataStore.edit { prefs ->
            val currentIds = prefs[KEY_BOOKMARK_IDS] ?: emptySet()
            val cache = prefs[KEY_BOOKMARK_CACHE_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, HadithItem>>(it) }.getOrDefault(emptyMap())
            }?.toMutableMap() ?: mutableMapOf()

            if (item.id in currentIds) {
                prefs[KEY_BOOKMARK_IDS] = currentIds - item.id
                cache.remove(item.id)
            } else {
                prefs[KEY_BOOKMARK_IDS] = currentIds + item.id
                cache[item.id] = item
            }
            prefs[KEY_BOOKMARK_CACHE_JSON] = json.encodeToString(cache)
        }
    }

    fun getShortHadithsSync(): List<HadithItem> {
        val all = runCatching { getDatabaseSync().hadiths }.getOrDefault(emptyList())
        val shorts = all.filter { it.isShort || it.englishTranslation.length <= 280 }
        return if (shorts.isNotEmpty()) shorts else all.take(20)
    }

    fun searchOffline(
        hadiths: List<HadithItem>,
        query: String,
        categoryId: String?
    ): List<HadithItem> {
        val byCat = if (categoryId == null || categoryId == "ALL") {
            hadiths
        } else {
            hadiths.filter { it.categoryId == categoryId }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return byCat
        val q = AzkarRepository.normalizeArabicForSearch(trimmed)
        return byCat.filter { h ->
            h.titleEn.lowercase().contains(q) ||
                h.englishTranslation.lowercase().contains(q) ||
                h.explanationEn.lowercase().contains(q) ||
                h.attributionEn.lowercase().contains(q) ||
                AzkarRepository.normalizeArabicForSearch(h.titleAr).contains(q) ||
                AzkarRepository.normalizeArabicForSearch(h.arabicText).contains(q) ||
                AzkarRepository.normalizeArabicForSearch(h.explanationAr).contains(q)
        }
    }

    companion object {
        private val KEY_BOOKMARK_IDS = stringSetPreferencesKey("hadith_bookmark_ids")
        private val KEY_BOOKMARK_CACHE_JSON = stringPreferencesKey("hadith_bookmark_cache_json")
    }
}
