package com.muslimhub.app.ui.hadith

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.HadeethEncListEntry
import com.muslimhub.app.data.model.HadithCategory
import com.muslimhub.app.data.model.HadithItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HadithSourceTab {
    OFFLINE,
    ONLINE,
    BOOKMARKS
}

class HadithViewModel(private val container: AppContainer) : ViewModel() {

    private val _categories = MutableStateFlow<List<HadithCategory>>(emptyList())
    val categories: StateFlow<List<HadithCategory>> = _categories.asStateFlow()

    private val _offlineHadiths = MutableStateFlow<List<HadithItem>>(emptyList())
    val offlineHadiths: StateFlow<List<HadithItem>> = _offlineHadiths.asStateFlow()

    private val _sourceTab = MutableStateFlow(HadithSourceTab.OFFLINE)
    val sourceTab: StateFlow<HadithSourceTab> = _sourceTab.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow("ALL")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlineEntries = MutableStateFlow<List<HadeethEncListEntry>>(emptyList())
    val onlineEntries: StateFlow<List<HadeethEncListEntry>> = _onlineEntries.asStateFlow()

    private val _onlineLoading = MutableStateFlow(false)
    val onlineLoading: StateFlow<Boolean> = _onlineLoading.asStateFlow()

    private val _onlineError = MutableStateFlow(false)
    val onlineError: StateFlow<Boolean> = _onlineError.asStateFlow()

    private val _onlinePage = MutableStateFlow(1)
    private val _onlineLastPage = MutableStateFlow(1)
    val canLoadMoreOnline: Boolean
        get() = !_isShowingCachedOffline.value && _onlinePage.value < _onlineLastPage.value

    private val _cachedCategoryCount = MutableStateFlow(0)
    val cachedCategoryCount: StateFlow<Int> = _cachedCategoryCount.asStateFlow()

    private val _isDownloadingCategory = MutableStateFlow(false)
    val isDownloadingCategory: StateFlow<Boolean> = _isDownloadingCategory.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0 to 0)
    val downloadProgress: StateFlow<Pair<Int, Int>> = _downloadProgress.asStateFlow()

    private val _isShowingCachedOffline = MutableStateFlow(false)
    val isShowingCachedOffline: StateFlow<Boolean> = _isShowingCachedOffline.asStateFlow()

    private val _cacheError = MutableStateFlow(false)
    val cacheError: StateFlow<Boolean> = _cacheError.asStateFlow()

    val bookmarkIds: StateFlow<Set<String>> = container.hadithRepository.bookmarkIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val bookmarkedOnlineMap: StateFlow<Map<String, HadithItem>> =
        container.hadithRepository.bookmarkedOnlineItemsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            val db = container.hadithRepository.getDatabase()
            _categories.value = db.categories
            _offlineHadiths.value = db.hadiths
        }
    }

    fun selectTab(tab: HadithSourceTab, language: AppLanguage) {
        _sourceTab.value = tab
        if (tab == HadithSourceTab.ONLINE && _onlineEntries.value.isEmpty() && !_onlineLoading.value) {
            loadOnline(language, reset = true)
        }
    }

    fun selectCategory(catId: String, language: AppLanguage) {
        _selectedCategoryId.value = catId
        if (_sourceTab.value == HadithSourceTab.ONLINE) {
            loadOnline(language, reset = true)
        }
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    fun filteredOffline(): List<HadithItem> =
        container.hadithRepository.searchOffline(
            hadiths = _offlineHadiths.value,
            query = _searchQuery.value,
            categoryId = _selectedCategoryId.value
        )

    fun bookmarkedList(ids: Set<String>, cachedOnline: Map<String, HadithItem>): List<HadithItem> {
        val offlineMap = _offlineHadiths.value.associateBy { it.id }
        val combined = ids.mapNotNull { id -> offlineMap[id] ?: cachedOnline[id] }
        return container.hadithRepository.searchOffline(
            hadiths = combined,
            query = _searchQuery.value,
            categoryId = _selectedCategoryId.value
        )
    }

    fun activeOnlineCategoryId(): String =
        _selectedCategoryId.value.let { if (it == "ALL") "5" else it }

    fun refreshCategoryCacheStatus(language: AppLanguage) {
        viewModelScope.launch {
            val cat = activeOnlineCategoryId()
            _cachedCategoryCount.value = container.hadithRepository.cachedCategoryCount(cat, language.code)
        }
    }

    fun loadOnline(language: AppLanguage, reset: Boolean) {
        viewModelScope.launch {
            _onlineLoading.value = true
            _onlineError.value = false
            _cacheError.value = false
            val targetPage = if (reset) 1 else _onlinePage.value + 1
            val q = _searchQuery.value.trim()
            val cat = activeOnlineCategoryId()
            _cachedCategoryCount.value = container.hadithRepository.cachedCategoryCount(cat, language.code)
            val result = if (q.isNotEmpty()) {
                container.hadithRepository.searchOnline(q, language.code, targetPage)
            } else {
                container.hadithRepository.fetchOnlineCategory(cat, language.code, targetPage)
            }
            result.onSuccess { (items, lastPage) ->
                _isShowingCachedOffline.value = false
                _onlineEntries.value = if (reset) items else (_onlineEntries.value + items).distinctBy { it.id }
                _onlinePage.value = targetPage
                _onlineLastPage.value = lastPage
            }.onFailure {
                if (q.isEmpty() && reset) {
                    val cached = container.hadithRepository.getCachedCategoryEntries(cat, language.code)
                    if (cached.isNotEmpty()) {
                        _onlineEntries.value = cached
                        _isShowingCachedOffline.value = true
                        _onlineError.value = false
                        _onlinePage.value = 1
                        _onlineLastPage.value = 1
                    } else {
                        _isShowingCachedOffline.value = false
                        _onlineError.value = true
                    }
                } else {
                    _onlineError.value = true
                }
            }
            _onlineLoading.value = false
        }
    }

    fun downloadCurrentCategoryForOffline(language: AppLanguage) {
        if (_isDownloadingCategory.value) return
        viewModelScope.launch {
            val cat = activeOnlineCategoryId()
            _isDownloadingCategory.value = true
            _cacheError.value = false
            _downloadProgress.value = 0 to 3
            val result = container.hadithRepository.downloadCategoryForOffline(
                categoryId = cat,
                languageCode = language.code,
                maxPages = 3
            ) { current, total ->
                _downloadProgress.value = current to total
            }
            result.onSuccess { count ->
                _cachedCategoryCount.value = count
                if (_onlineEntries.value.isEmpty()) {
                    _onlineEntries.value = container.hadithRepository.getCachedCategoryEntries(cat, language.code)
                    _onlineError.value = false
                }
            }.onFailure {
                _cacheError.value = true
            }
            _isDownloadingCategory.value = false
        }
    }

    fun toggleBookmark(item: HadithItem) {
        viewModelScope.launch {
            container.hadithRepository.toggleBookmark(item)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HadithViewModel(container) as T
    }
}
