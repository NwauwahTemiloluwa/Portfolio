package com.example.data

import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth combining the 15 built-in portfolio entries with locally
 * persisted user-published posts, bookmarks, and theme preference.
 */
class PortfolioRepository(
    private val bookmarkStore: BookmarkStore,
    private val customPostStore: CustomPostStore
) {

    val profile: AuthorProfile
        get() = PortfolioData.authorProfile

    val allItemsFlow: Flow<List<PortfolioItem>> = customPostStore.userPosts.map { userPosts ->
        userPosts + PortfolioContentItems.all
    }

    val currentAllItems: List<PortfolioItem>
        get() = customPostStore.userPosts.value + PortfolioContentItems.all

    val userPostsCount: Int
        get() = customPostStore.userPosts.value.size

    val bookmarkedIds: Flow<Set<String>> = bookmarkStore.bookmarkedIds

    val themeMode: Flow<ThemeMode> = bookmarkStore.themeMode

    fun getItemById(id: String): PortfolioItem? = currentAllItems.find { it.id == id }

    fun getRelatedItems(item: PortfolioItem, allItems: List<PortfolioItem>, limit: Int = 3): List<PortfolioItem> {
        val sameCategory = allItems.filter { it.id != item.id && it.category == item.category }
        val others = allItems.filter { it.id != item.id && it.category != item.category && it.featured }
        return (sameCategory + others).take(limit)
    }

    suspend fun saveUserPost(post: PortfolioItem) = customPostStore.upsertPost(post)

    suspend fun deleteUserPost(postId: String) {
        customPostStore.deletePost(postId)
        bookmarkStore.removeBookmark(postId)
    }

    fun exportPostsJson(includeBuiltIn: Boolean): String {
        val items = if (includeBuiltIn) {
            currentAllItems
        } else {
            customPostStore.userPosts.value
        }
        return customPostStore.exportToJson(items)
    }

    suspend fun importPostsJson(rawJson: String): ImportResult = customPostStore.importFromJson(rawJson)

    suspend fun toggleBookmark(itemId: String): Boolean = bookmarkStore.toggleBookmark(itemId)

    suspend fun setThemeMode(mode: ThemeMode) = bookmarkStore.setThemeMode(mode)
}
