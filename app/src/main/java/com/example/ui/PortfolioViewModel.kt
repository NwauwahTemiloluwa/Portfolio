package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AuthorProfile
import com.example.data.ImportResult
import com.example.data.PortfolioCategory
import com.example.data.PortfolioItem
import com.example.data.PortfolioRepository
import com.example.data.SortOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PortfolioUiState(
    val profile: AuthorProfile,
    val allItems: List<PortfolioItem>,
    val featuredItems: List<PortfolioItem>,
    val homeCategory: PortfolioCategory = PortfolioCategory.ALL,
    val archiveCategory: PortfolioCategory = PortfolioCategory.ALL,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NEWEST,
    val isArchiveGrid: Boolean = false,
    val bookmarkedIds: Set<String> = emptySet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val userPostsCount: Int
        get() = allItems.count { it.isUserCreated }

    val homeDispatches: List<PortfolioItem>
        get() = allItems
            .filter { homeCategory == PortfolioCategory.ALL || it.category == homeCategory }
            .sortedByDescending { it.dateIso }

    val archiveResults: List<PortfolioItem>
        get() {
            val q = searchQuery.trim().lowercase()
            val filtered = allItems.filter { item ->
                val matchesCat = archiveCategory == PortfolioCategory.ALL || item.category == archiveCategory
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.clientOrPublication.lowercase().contains(q) ||
                    item.category.displayName.lowercase().contains(q) ||
                    item.tags.any { it.lowercase().contains(q) }
                matchesCat && matchesQuery
            }
            return when (sortOption) {
                SortOption.NEWEST -> filtered.sortedByDescending { it.dateIso }
                SortOption.OLDEST -> filtered.sortedBy { it.dateIso }
                SortOption.CATEGORY -> filtered.sortedWith(
                    compareBy<PortfolioItem> { it.category.ordinal }
                        .thenByDescending { it.dateIso }
                )
            }
        }

    val savedItems: List<PortfolioItem>
        get() = allItems
            .filter { bookmarkedIds.contains(it.id) }
            .sortedByDescending { it.dateIso }
}

private data class FilterControlsState(
    val homeCategory: PortfolioCategory = PortfolioCategory.ALL,
    val archiveCategory: PortfolioCategory = PortfolioCategory.ALL,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NEWEST,
    val isArchiveGrid: Boolean = false
)

class PortfolioViewModel(
    private val repository: PortfolioRepository
) : ViewModel() {

    private val controls = MutableStateFlow(FilterControlsState())

    val uiState: StateFlow<PortfolioUiState> = combine(
        controls,
        repository.allItemsFlow,
        repository.bookmarkedIds,
        repository.themeMode
    ) { ctrl, items, bookmarks, theme ->
        val featured = items.filter { it.featured }.sortedByDescending { it.dateIso }
        PortfolioUiState(
            profile = repository.profile,
            allItems = items,
            featuredItems = featured,
            homeCategory = ctrl.homeCategory,
            archiveCategory = ctrl.archiveCategory,
            searchQuery = ctrl.searchQuery,
            sortOption = ctrl.sortOption,
            isArchiveGrid = ctrl.isArchiveGrid,
            bookmarkedIds = bookmarks,
            themeMode = theme
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PortfolioUiState(
            profile = repository.profile,
            allItems = repository.currentAllItems,
            featuredItems = repository.currentAllItems.filter { it.featured }.sortedByDescending { it.dateIso }
        )
    )

    fun selectHomeCategory(category: PortfolioCategory) {
        controls.value = controls.value.copy(homeCategory = category)
    }

    fun selectArchiveCategory(category: PortfolioCategory) {
        controls.value = controls.value.copy(archiveCategory = category)
    }

    fun updateSearchQuery(query: String) {
        controls.value = controls.value.copy(searchQuery = query)
    }

    fun selectSortOption(option: SortOption) {
        controls.value = controls.value.copy(sortOption = option)
    }

    fun toggleArchiveLayout() {
        controls.value = controls.value.copy(isArchiveGrid = !controls.value.isArchiveGrid)
    }

    fun resetArchiveFilters() {
        controls.value = controls.value.copy(
            archiveCategory = PortfolioCategory.ALL,
            searchQuery = "",
            sortOption = SortOption.NEWEST
        )
    }

    fun jumpToArchiveWithCategory(category: PortfolioCategory) {
        controls.value = controls.value.copy(
            archiveCategory = category,
            searchQuery = ""
        )
    }

    fun getItemById(id: String): PortfolioItem? = uiState.value.allItems.find { it.id == id }
        ?: repository.getItemById(id)

    fun getRelatedItems(item: PortfolioItem): List<PortfolioItem> =
        repository.getRelatedItems(item, uiState.value.allItems)

    fun savePost(post: PortfolioItem, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveUserPost(post)
            onSaved()
        }
    }

    fun deletePost(postId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteUserPost(postId)
            onDeleted()
        }
    }

    fun exportPostsJson(includeBuiltIn: Boolean): String =
        repository.exportPostsJson(includeBuiltIn)

    fun importPostsJson(rawJson: String, onResult: (ImportResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.importPostsJson(rawJson)
            onResult(result)
        }
    }

    fun toggleBookmark(itemId: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(itemId)
            onResult(added)
        }
    }

    fun cycleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
            repository.setThemeMode(next)
        }
    }

    companion object {
        fun factory(repository: PortfolioRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PortfolioViewModel(repository) as T
                }
            }
    }
}
