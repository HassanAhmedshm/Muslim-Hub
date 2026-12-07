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
        get() = _onlinePage.value < _onlineLastPage.value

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

    fun loadOnline(language: AppLanguage, reset: Boolean) {
        viewModelScope.launch {
            _onlineLoading.value = true
            _onlineError.value = false
            val targetPage = if (reset) 1 else _onlinePage.value + 1
            val q = _searchQuery.value.trim()
            val result = if (q.isNotEmpty()) {
                container.hadithRepository.searchOnline(q, language.code, targetPage)
            } else {
                val cat = _selectedCategoryId.value.let { if (it == "ALL") "5" else it }
                container.hadithRepository.fetchOnlineCategory(cat, language.code, targetPage)
            }
            result.onSuccess { (items, lastPage) ->
                _onlineEntries.value = if (reset) items else (_onlineEntries.value + items).distinctBy { it.id }
                _onlinePage.value = targetPage
                _onlineLastPage.value = lastPage
            }.onFailure {
                _onlineError.value = true
            }
            _onlineLoading.value = false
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
