package com.muslimhub.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.IslamHouseItem
import com.muslimhub.app.data.model.IslamHouseType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryTab {
    BOOKS,
    ARTICLES,
    AUDIOS,
    SAVED;

    fun toApiType(): IslamHouseType? = when (this) {
        BOOKS -> IslamHouseType.BOOKS
        ARTICLES -> IslamHouseType.ARTICLES
        AUDIOS -> IslamHouseType.AUDIOS
        SAVED -> null
    }
}

class IslamicLibraryViewModel(private val container: AppContainer) : ViewModel() {

    private val _selectedTab = MutableStateFlow(LibraryTab.BOOKS)
    val selectedTab: StateFlow<LibraryTab> = _selectedTab.asStateFlow()

    private val _items = MutableStateFlow<List<IslamHouseItem>>(emptyList())
    val items: StateFlow<List<IslamHouseItem>> = _items.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    private val _showingOfflineCache = MutableStateFlow(false)
    val showingOfflineCache: StateFlow<Boolean> = _showingOfflineCache.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    private val _totalPages = MutableStateFlow(1)
    val canLoadMore: Boolean
        get() = !_showingOfflineCache.value &&
            _selectedTab.value != LibraryTab.SAVED &&
            _currentPage.value < _totalPages.value

    private val _selectedItem = MutableStateFlow<IslamHouseItem?>(null)
    val selectedItem: StateFlow<IslamHouseItem?> = _selectedItem.asStateFlow()

    private val _loadingDetail = MutableStateFlow(false)
    val loadingDetail: StateFlow<Boolean> = _loadingDetail.asStateFlow()

    val bookmarkedItems: StateFlow<Map<Long, IslamHouseItem>> =
        container.islamHouseRepository.bookmarkedItemsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun selectTab(tab: LibraryTab, language: AppLanguage) {
        if (_selectedTab.value == tab && (_items.value.isNotEmpty() || tab == LibraryTab.SAVED)) return
        _selectedTab.value = tab
        if (tab != LibraryTab.SAVED) {
            load(language, reset = true)
        }
    }

    fun load(language: AppLanguage, reset: Boolean) {
        val apiType = _selectedTab.value.toApiType() ?: return
        viewModelScope.launch {
            _loading.value = true
            _error.value = false
            val page = if (reset) 1 else _currentPage.value + 1
            val result = container.islamHouseRepository.fetchList(
                type = apiType,
                languageCode = language.code,
                page = page,
                limit = 20
            )
            result.onSuccess { resp ->
                _showingOfflineCache.value = false
                _items.value = if (reset) resp.data else (_items.value + resp.data).distinctBy { it.id }
                _currentPage.value = resp.links?.currentPage ?: page
                _totalPages.value = resp.links?.pagesNumber ?: page
            }.onFailure {
                if (reset) {
                    val cached = container.islamHouseRepository.getCachedList(apiType, language.code)
                    if (cached.isNotEmpty()) {
                        _items.value = cached
                        _showingOfflineCache.value = true
                        _error.value = false
                        _currentPage.value = 1
                        _totalPages.value = 1
                    } else {
                        _items.value = emptyList()
                        _showingOfflineCache.value = false
                        _error.value = true
                    }
                } else {
                    _error.value = true
                }
            }
            _loading.value = false
        }
    }

    fun openItemDetail(item: IslamHouseItem, language: AppLanguage) {
        _selectedItem.value = item
        if (item.attachments.isNotEmpty() && !item.effectiveDescription().isNullOrBlank()) {
            return
        }
        viewModelScope.launch {
            _loadingDetail.value = true
            container.islamHouseRepository.fetchItemDetail(item.id, language.code)
                .onSuccess { detailed ->
                    if (_selectedItem.value?.id == detailed.id) {
                        _selectedItem.value = detailed
                    }
                }
            _loadingDetail.value = false
        }
    }

    fun dismissItemDetail() {
        _selectedItem.value = null
    }

    fun toggleBookmark(item: IslamHouseItem) {
        viewModelScope.launch {
            container.islamHouseRepository.toggleBookmark(item)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IslamicLibraryViewModel(container) as T
    }
}
