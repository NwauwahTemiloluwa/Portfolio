package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.folioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "folio_preferences"
)

class BookmarkStore(private val context: Context) {

    private object Keys {
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_item_ids")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val bookmarkedIds: Flow<Set<String>> = context.folioDataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
    }

    val themeMode: Flow<ThemeMode> = context.folioDataStore.data.map { prefs ->
        ThemeMode.fromKey(prefs[Keys.THEME_MODE])
    }

    suspend fun toggleBookmark(itemId: String): Boolean {
        var added = false
        context.folioDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            if (current.contains(itemId)) {
                prefs[Keys.BOOKMARKED_IDS] = current - itemId
                added = false
            } else {
                prefs[Keys.BOOKMARKED_IDS] = current + itemId
                added = true
            }
        }
        return added
    }

    suspend fun removeBookmark(itemId: String) {
        context.folioDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            if (current.contains(itemId)) {
                prefs[Keys.BOOKMARKED_IDS] = current - itemId
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.folioDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }
}
