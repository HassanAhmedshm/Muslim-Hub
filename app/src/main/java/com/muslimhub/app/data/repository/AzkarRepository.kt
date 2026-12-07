package com.muslimhub.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muslimhub.app.data.model.AzkarCategory
import com.muslimhub.app.data.model.AzkarDatabase
import com.muslimhub.app.data.model.AzkarGroup
import com.muslimhub.app.data.model.ShortDhikrItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.azkarDataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_hub_azkar")

class AzkarRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedCategories: List<AzkarCategory>? = null

    val favoriteIdsFlow: Flow<Set<Int>> = context.azkarDataStore.data.map { prefs ->
        (prefs[KEY_FAVORITES] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    val dailyProgressFlow: Flow<Map<Int, Int>> = context.azkarDataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        val storedDate = prefs[KEY_PROGRESS_DATE]
        if (storedDate != today) {
            emptyMap()
        } else {
            val raw = prefs[KEY_PROGRESS_MAP] ?: return@map emptyMap()
            runCatching { json.decodeFromString<Map<Int, Int>>(raw) }.getOrDefault(emptyMap())
        }
    }

    suspend fun getAllCategories(): List<AzkarCategory> {
        cachedCategories?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedCategories?.let { return@withContext it }
            loadAllCategories()
        }
    }

    fun getAllCategoriesSync(): List<AzkarCategory> {
        cachedCategories?.let { return it }
        return loadAllCategories()
    }

    /** Hisn al-Muslim adhkar plus the curated du'a collection (Qur'an & Sunnah, by occasion). */
    private fun loadAllCategories(): List<AzkarCategory> {
        val hisn = loadCategories("azkar.json")
        val duas = runCatching { loadCategories("duas.json") }.getOrDefault(emptyList())
        return (hisn + duas).also { cachedCategories = it }
    }

    private fun loadCategories(assetName: String): List<AzkarCategory> {
        val text = context.assets.open(assetName).bufferedReader().use { it.readText() }
        return json.decodeFromString<AzkarDatabase>(text).categories
    }

    suspend fun getCategoryById(id: Int): AzkarCategory? =
        getAllCategories().firstOrNull { it.id == id }

    suspend fun toggleFavorite(itemId: Int) {
        val idStr = itemId.toString()
        context.azkarDataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITES] ?: emptySet()
            prefs[KEY_FAVORITES] = if (idStr in current) current - idStr else current + idStr
        }
    }

    suspend fun incrementItemCount(itemId: Int, maxRepeat: Int) {
        val today = LocalDate.now().toString()
        context.azkarDataStore.edit { prefs ->
            val existing = if (prefs[KEY_PROGRESS_DATE] == today) {
                prefs[KEY_PROGRESS_MAP]?.let {
                    runCatching { json.decodeFromString<Map<Int, Int>>(it) }.getOrDefault(emptyMap())
                } ?: emptyMap()
            } else {
                emptyMap()
            }
            val currentVal = existing[itemId] ?: 0
            if (currentVal < maxRepeat) {
                val updated = existing.toMutableMap().apply { put(itemId, currentVal + 1) }
                prefs[KEY_PROGRESS_DATE] = today
                prefs[KEY_PROGRESS_MAP] = json.encodeToString(updated)
            }
        }
    }

    suspend fun resetCategoryProgress(itemIds: List<Int>) {
        val today = LocalDate.now().toString()
        context.azkarDataStore.edit { prefs ->
            if (prefs[KEY_PROGRESS_DATE] != today) return@edit
            val existing = prefs[KEY_PROGRESS_MAP]?.let {
                runCatching { json.decodeFromString<Map<Int, Int>>(it) }.getOrDefault(emptyMap())
            } ?: emptyMap()
            val updated = existing.toMutableMap().apply {
                itemIds.forEach { remove(it) }
            }
            prefs[KEY_PROGRESS_MAP] = json.encodeToString(updated)
        }
    }

    fun searchCategories(
        categories: List<AzkarCategory>,
        query: String,
        group: AzkarGroup
    ): List<AzkarCategory> {
        val byGroup = if (group == AzkarGroup.ALL) {
            categories
        } else {
            categories.filter { it.azkarGroup() == group }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return byGroup
        val normQuery = normalizeArabicForSearch(trimmed.lowercase())
        return byGroup.filter { cat ->
            normalizeArabicForSearch(cat.titleAr).contains(normQuery) ||
                cat.titleEn.lowercase().contains(normQuery) ||
                cat.items.any { item ->
                    normalizeArabicForSearch(item.arabic).contains(normQuery) ||
                        item.translation.lowercase().contains(normQuery) ||
                        item.transliteration.lowercase().contains(normQuery)
                }
        }
    }

    fun getShortDhikrPool(): List<ShortDhikrItem> {
        val cats = runCatching { getAllCategoriesSync() }.getOrDefault(emptyList())
        val priorityCats = cats.filter { it.id in setOf(27, 25, 28, 1, 130, 129) }
        val pool = priorityCats.flatMap { it.items }
            .filter { it.arabic.length in 15..220 && it.translation.isNotBlank() }
            .distinctBy { it.arabic }
            .map { ShortDhikrItem(it.id, it.arabic, it.translation, it.repeat) }
        if (pool.isNotEmpty()) return pool
        return FALLBACK_SHORT_DHIKR
    }

    companion object {
        private val KEY_FAVORITES = stringSetPreferencesKey("azkar_favorites")
        private val KEY_PROGRESS_DATE = stringPreferencesKey("azkar_progress_date")
        private val KEY_PROGRESS_MAP = stringPreferencesKey("azkar_progress_map")

        private val ARABIC_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

        fun normalizeArabicForSearch(input: String): String {
            return ARABIC_DIACRITICS_REGEX.replace(input, "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .lowercase()
        }

        val FALLBACK_SHORT_DHIKR = listOf(
            ShortDhikrItem(1, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "Glory is to Allah and praise is to Him; Glory is to Allah the Almighty.", 3),
            ShortDhikrItem(2, "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "None has the right to be worshipped but Allah alone; to Him belongs all sovereignty and praise, and He is Omnipotent over all things.", 10),
            ShortDhikrItem(3, "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "I seek the forgiveness of Allah and repent to Him.", 100),
            ShortDhikrItem(4, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "O Allah, send peace and blessings upon our Prophet Muhammad.", 10),
            ShortDhikrItem(5, "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "There is no might nor power except by Allah.", 1),
            ShortDhikrItem(6, "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Allah is Sufficient for us, and He is the Best Disposer of affairs.", 7),
            ShortDhikrItem(7, "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ", "My Lord, forgive me and accept my repentance; You are the Accepter of Repentance, the Most Merciful.", 1),
            ShortDhikrItem(8, "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ", "O Ever-Living, O Sustainer, in Your mercy I seek relief.", 1)
        )
    }
}
