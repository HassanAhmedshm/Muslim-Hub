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
import java.util.concurrent.ConcurrentHashMap

private val Context.hadithDataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_hub_hadiths")

class HadithRepository(
    private val context: Context,
    private val apiClient: HadeethEncApiClient = HadeethEncApiClient()
) {

    private val json = Json { ignoreUnknownKeys = true }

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

        val bookmarkedCached = bookmarkedOnlineItemsFlow.first()[id]
        if (bookmarkedCached != null) {
            onlineDetailCache[id] = bookmarkedCached
            return Result.success(bookmarkedCached)
        }

        val fetched = apiClient.fetchBilingualDetail(id, categoryIdFallback)
        fetched.getOrNull()?.let { onlineDetailCache[id] = it }
        return fetched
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
