package com.muslimhub.app.ui.azkar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.data.model.AzkarCategory
import com.muslimhub.app.data.model.AzkarGroup
import com.muslimhub.app.data.model.AzkarItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AzkarViewModel(private val container: AppContainer) : ViewModel() {

    private val _categories = MutableStateFlow<List<AzkarCategory>>(emptyList())
    val categories: StateFlow<List<AzkarCategory>> = _categories.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGroup = MutableStateFlow(AzkarGroup.ALL)
    val selectedGroup: StateFlow<AzkarGroup> = _selectedGroup.asStateFlow()

    val favoriteIds: StateFlow<Set<Int>> = container.azkarRepository.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val dailyProgress: StateFlow<Map<Int, Int>> = container.azkarRepository.dailyProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            _categories.value = container.azkarRepository.getAllCategories()
        }
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectGroup(group: AzkarGroup) {
        _selectedGroup.value = group
    }

    fun filteredCategories(): List<AzkarCategory> =
        container.azkarRepository.searchCategories(
            categories = _categories.value,
            query = _searchQuery.value,
            group = _selectedGroup.value
        )

    fun favoriteItems(favIds: Set<Int>): List<AzkarItem> =
        _categories.value.flatMap { it.items }.filter { it.id in favIds }

    fun incrementCount(item: AzkarItem) {
        viewModelScope.launch {
            container.azkarRepository.incrementItemCount(item.id, item.repeat)
        }
    }

    fun toggleFavorite(itemId: Int) {
        viewModelScope.launch {
            container.azkarRepository.toggleFavorite(itemId)
        }
    }

    fun resetCategory(category: AzkarCategory) {
        viewModelScope.launch {
            container.azkarRepository.resetCategoryProgress(category.items.map { it.id })
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AzkarViewModel(container) as T
    }
}
