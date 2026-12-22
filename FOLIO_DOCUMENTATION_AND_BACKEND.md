# Folio — Technical Documentation & Data-Layer ("Backend") Source

> **Overview:** Folio is a minimalist editorial portfolio Android app built with Kotlin and Jetpack Compose (Material 3). It runs **100% locally on-device** with no remote server, database, or login wall. Its "backend" is a reactive Kotlin data layer combining 15 built-in entries, local JSON file persistence for user-created posts, and Jetpack DataStore for bookmarks and theme preferences.

---

## 1. Tech Stack & Project Structure

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Persistence:** Internal JSON file (`org.json`, atomic writes via `.tmp` rename) + Jetpack DataStore (`Preferences`)
- **Networking / Images:** Coil Compose (`io.coil-kt:coil-compose:2.7.0`) for optional remote Cover Image URLs (`android.permission.INTERNET` declared in `AndroidManifest.xml`)
- **Typography (bundled locally in `app/src/main/res/font/`):** `Playfair Display`, `Inter`, `JetBrains Mono`
- **Build Target:** `minSdk = 24`, `targetSdk = 37`, `applicationId = com.aistudio.editorialfolio.vnrqtx`

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # App entry point, DI wiring, edge-to-edge setup
├── data/
│   ├── PortfolioModels.kt           # Domain models, categories, content blocks
│   ├── PortfolioData.kt             # Author profile & static accessors
│   ├── PortfolioContentItems.kt     # 15 built-in portfolio entries (3 per category)
│   ├── PortfolioRepository.kt       # Single source of truth merging static + local posts
│   ├── CustomPostStore.kt           # Local JSON file persistence + Export/Import JSON
│   ├── BookmarkStore.kt             # DataStore for bookmarks & theme mode
│   └── MarkdownParser.kt            # Markdown ↔ ContentBlock, reading time, date utils
└── ui/
    ├── FolioApp.kt                  # NavHost, responsive bottom bar / side rail, dialogs
    ├── PortfolioViewModel.kt        # Reactive StateFlow, filters, sorting, CRUD actions
    ├── theme/
    │   ├── Color.kt                 # Paper/Slate tokens & category accents
    │   ├── Theme.kt                 # FolioTheme & FolioExtendedColors
    │   └── Type.kt                  # Playfair Display / Inter / JetBrains Mono scales
    ├── components/
    │   ├── EditorialComponents.kt   # Cover art (drawable/Coil/Canvas), cards, chips
    │   ├── ContentBlockRenderer.kt  # Shared Reader & Editor Preview block renderer
    │   ├── JsonBackupDialog.kt      # Export / Import JSON modal (copy, share, SAF file picker)
    │   └── FolioActions.kt          # Share intent, external URL, email, clipboard helpers
    └── screens/
        ├── HomeScreen.kt            # Hero, portrait, quick links, Featured carousel, Dispatches
        ├── ArchiveScreen.kt         # Search, category chips, sort, list/grid toggle
        ├── SavedScreen.kt           # Bookmarked reading list
        ├── AboutScreen.kt           # Bio, skills, timeline, contact card, data backup card
        ├── DetailScreen.kt          # Distraction-free Reader + Edit/Delete for authored posts
        └── ComposePostScreen.kt     # Markdown editor + live Preview + metadata fields
```

---

## 2. Design System Tokens

| Token | Light Mode (Archival Paper) | Dark Mode (Ink Slate) |
| --- | --- | --- |
| Background | `#FAF9F6` | `#0F1115` |
| Surface | `#FFFFFF` | `#161920` |
| Hairline Border | `#E2DDD3` | `#2A2F3A` |
| Writing Accent | `#B84A39` | `#E88675` |
| Marketing Accent | `#9C6615` | `#E6B562` |
| Science Accent | `#1D6A5E` | `#6BC0B0` |
| Tech Accent | `#244E8F` | `#82ACEF` |
| Documentation Accent | `#4F487D` | `#A9A2DE` |

---

## 3. Architecture & Data Flow

```text
Compose UI (Home / Archive / Saved / About / Detail / ComposePost)
        │  collectAsStateWithLifecycle()
        ▼
PortfolioViewModel  (filters, search, sort, layout state + CRUD & backup actions)
        │
        ▼
PortfolioRepository (merges static + user posts, handles delete + bookmark cleanup)
   ├── PortfolioData / PortfolioContentItems  → 15 built-in entries (3 per category) + profile
   ├── CustomPostStore                        → filesDir/folio_user_posts.json + JSON Export/Import
   ├── BookmarkStore                          → DataStore ("folio_preferences")
   └── MarkdownParser                         → Markdown ↔ ContentBlock, reading time, ISO dates
```

### Local Persistence Map

| Data | Mechanism | Location / Key |
| --- | --- | --- |
| Built-in entries (15) & profile | Static Kotlin objects | `PortfolioContentItems.kt`, `PortfolioData.kt` |
| User-published & imported posts | Internal JSON file (atomic write via `.tmp`) | `context.filesDir/folio_user_posts.json` |
| Bookmarked post IDs | Jetpack DataStore (`Preferences`) | `folio_preferences` → `bookmarked_item_ids` |
| Theme preference | Jetpack DataStore (`Preferences`) | `folio_preferences` → `theme_mode` (`system` / `light` / `dark`) |

---

## 4. Navigation Routes (`FolioRoutes`)

| Route | Screen | Notes |
| --- | --- | --- |
| `home` | `HomeScreen` | Hero, Featured Work carousel, category chips, Latest Dispatches, `+ New Post`, theme toggle |
| `archive` | `ArchiveScreen` | Search, category chips, Newest/Oldest/Category sort, list/grid toggle, `+ New Post` |
| `saved` | `SavedScreen` | Persisted bookmarks with bottom-bar / rail badge count |
| `about` | `AboutScreen` | Portrait, full bio, Core Disciplines, timeline, Work With Me card, social links, JSON backup card |
| `detail/{itemId}` | `DetailScreen` | Distraction-free Reader; shows Edit/Delete buttons & confirmation dialog when `isUserCreated == true` |
| `compose` | `ComposePostScreen` | New post Markdown editor + live Preview + date picker + auto reading time + featured toggle |
| `edit/{itemId}` | `ComposePostScreen` | Edit mode pre-populated with `rawMarkdown` and metadata |

---

## 5. JSON Export / Import Schema

```json
{
  "format": "folio-portfolio-backup",
  "version": 1,
  "exportedAt": "2026-12-22",
  "posts": [
    {
      "id": "user_a1b2c3d4",
      "title": "Field Notes on API Clarity",
      "summary": "A short note on designing readable developer guides.",
      "category": "DOCUMENTATION",
      "dateIso": "2026-12-22",
      "displayDate": "Dec 22, 2026",
      "readTimeMinutes": 3,
      "featured": true,
      "clientOrPublication": "Folio Dispatch",
      "role": "Author",
      "liveUrl": "https://example.com/api-clarity",
      "coverImageUrl": "https://example.com/cover.jpg",
      "plateStyle": "SWISS_GRID",
      "monogram": "FN",
      "tags": ["API", "Docs"],
      "isUserCreated": true,
      "rawMarkdown": "## Intro\nReadable docs save hours.",
      "blocks": [
        { "type": "heading", "text": "Intro" },
        { "type": "paragraph", "text": "Readable docs save hours." }
      ]
    }
  ]
}
```

- **Valid `category` values:** `WRITING`, `MARKETING`, `SCIENCE`, `TECH`, `DOCUMENTATION`
- **Valid `blocks[].type` values:** `heading`, `paragraph`, `bullet_list`, `callout`, `quote`, `metrics_grid`, `code`
- **Valid `plateStyle` values:** `RULED_LINES`, `CONCENTRIC_ARCS`, `SWISS_GRID`, `PRISM_DIAGONAL`, `MODULAR_BLOCKS`
- **Accepted import roots:** `{ "posts": [...] }`, `{ "items": [...] }`, raw JSON array `[...]`, or a single post object `{ "title": ... }`.
- **Conflict handling:** Imported posts whose `id` collides with one of the 15 built-in IDs are assigned a fresh `import_<uuid>` ID. Matching user-created IDs update in place.

---

## 6. Verbatim Data-Layer & ViewModel Source Code

### 6.1 `app/src/main/java/com/example/data/PortfolioModels.kt`

```kotlin
package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FolioExtendedColors

/**
 * Portfolio disciplines used across filters, archive sorting, and category accents.
 */
enum class PortfolioCategory(
    val displayName: String,
    val shortCode: String
) {
    ALL("All", "ALL"),
    WRITING("Writing", "WRT"),
    MARKETING("Marketing", "MKT"),
    SCIENCE("Science", "SCI"),
    TECH("Tech", "TCH"),
    DOCUMENTATION("Documentation", "DOC");

    fun accentColor(colors: FolioExtendedColors): Color = when (this) {
        ALL -> colors.inkTertiary
        WRITING -> colors.accentWriting
        MARKETING -> colors.accentMarketing
        SCIENCE -> colors.accentScience
        TECH -> colors.accentTech
        DOCUMENTATION -> colors.accentDocs
    }

    companion object {
        val filterTabs: List<PortfolioCategory> = listOf(
            ALL, WRITING, MARKETING, SCIENCE, TECH, DOCUMENTATION
        )
        val publishable: List<PortfolioCategory> = listOf(
            WRITING, MARKETING, SCIENCE, TECH, DOCUMENTATION
        )
    }
}

enum class SortOption(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    CATEGORY("By category")
}

/**
 * Visual plate motif used by bespoke Compose Canvas covers when [PortfolioItem.coverResId] is null.
 */
enum class EditorialPlateStyle {
    RULED_LINES,
    CONCENTRIC_ARCS,
    SWISS_GRID,
    PRISM_DIAGONAL,
    MODULAR_BLOCKS
}

data class MetricItem(
    val value: String,
    val label: String,
    val context: String? = null
)

/**
 * Structured content blocks rendered in the distraction-free Detail / Reader View.
 */
sealed class ContentBlock {
    data class Heading(val text: String) : ContentBlock()
    data class Paragraph(val text: String) : ContentBlock()
    data class BulletList(val items: List<String>) : ContentBlock()
    data class Callout(val title: String, val body: String) : ContentBlock()
    data class Quote(val text: String, val attribution: String) : ContentBlock()
    data class MetricsGrid(val metrics: List<MetricItem>) : ContentBlock()
    data class CodeBlock(
        val language: String,
        val caption: String? = null,
        val code: String
    ) : ContentBlock()
}

/**
 * Single portfolio entry. Built-in items live in [PortfolioData]; user-published items are persisted locally.
 */
data class PortfolioItem(
    val id: String,
    val title: String,
    val summary: String,
    val category: PortfolioCategory,
    val dateIso: String,
    val displayDate: String,
    val readTimeMinutes: Int,
    val featured: Boolean = false,
    val clientOrPublication: String,
    val role: String,
    val liveUrl: String,
    @DrawableRes val coverResId: Int? = null,
    val coverImageUrl: String? = null,
    val plateStyle: EditorialPlateStyle = EditorialPlateStyle.RULED_LINES,
    val monogram: String,
    val tags: List<String>,
    val blocks: List<ContentBlock>,
    val isUserCreated: Boolean = false,
    val rawMarkdown: String? = null
)

data class SocialLink(
    val id: String,
    val label: String,
    val handle: String,
    val url: String
)

data class SkillGroup(
    val domain: String,
    val category: PortfolioCategory,
    val skills: List<String>
)

data class TimelineHighlight(
    val year: String,
    val title: String,
    val organization: String,
    val description: String
)

data class AuthorProfile(
    val fullName: String,
    val firstName: String,
    val mastheadTag: String,
    val shortBio: String,
    val fullBio: List<String>,
    val location: String,
    val availability: String,
    val email: String,
    @DrawableRes val avatarResId: Int,
    val socialLinks: List<SocialLink>,
    val skillGroups: List<SkillGroup>,
    val timeline: List<TimelineHighlight>
)
```

### 6.2 `app/src/main/java/com/example/data/PortfolioRepository.kt`

```kotlin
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
```

### 6.3 `app/src/main/java/com/example/data/BookmarkStore.kt`

```kotlin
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
```

### 6.4 `app/src/main/java/com/example/data/CustomPostStore.kt`

```kotlin
package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

sealed class ImportResult {
    data class Success(val importedCount: Int) : ImportResult()
    data class Error(val reason: String) : ImportResult()
}

/**
 * Local file-backed JSON store for user-published portfolio entries.
 * Serves as the Android equivalent of browser localStorage with full JSON Export/Import support.
 */
class CustomPostStore(context: Context) {

    private val storageFile = File(context.filesDir, FILE_NAME)
    private val _userPosts = MutableStateFlow(loadFromDisk())
    val userPosts: StateFlow<List<PortfolioItem>> = _userPosts.asStateFlow()

    suspend fun upsertPost(post: PortfolioItem) = withContext(Dispatchers.IO) {
        val current = _userPosts.value.toMutableList()
        val normalized = post.copy(isUserCreated = true)
        val idx = current.indexOfFirst { it.id == normalized.id }
        if (idx >= 0) {
            current[idx] = normalized
        } else {
            current.add(0, normalized)
        }
        persistToDisk(current)
        _userPosts.value = current
    }

    suspend fun deletePost(postId: String) = withContext(Dispatchers.IO) {
        val updated = _userPosts.value.filterNot { it.id == postId }
        persistToDisk(updated)
        _userPosts.value = updated
    }

    fun exportToJson(items: List<PortfolioItem>): String {
        val root = JSONObject()
        root.put("format", "folio-portfolio-backup")
        root.put("version", 1)
        root.put("exportedAt", MarkdownParser.todayIso())
        val array = JSONArray()
        items.forEach { item -> array.put(itemToJson(item)) }
        root.put("posts", array)
        return root.toString(2)
    }

    suspend fun importFromJson(rawJson: String): ImportResult = withContext(Dispatchers.IO) {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return@withContext ImportResult.Error("JSON input is empty.")
        }
        val array: JSONArray = try {
            if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val obj = JSONObject(trimmed)
                when {
                    obj.has("posts") -> obj.getJSONArray("posts")
                    obj.has("items") -> obj.getJSONArray("items")
                    obj.has("title") -> JSONArray().put(obj)
                    else -> return@withContext ImportResult.Error("Expected a 'posts' array or array of post objects.")
                }
            }
        } catch (e: Exception) {
            return@withContext ImportResult.Error(e.message ?: "Invalid JSON syntax.")
        }

        val builtInIds = PortfolioContentItems.all.map { it.id }.toSet()
        val parsedPosts = mutableListOf<PortfolioItem>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val item = jsonToItem(obj, builtInIds) ?: continue
            parsedPosts.add(item)
        }

        if (parsedPosts.isEmpty()) {
            return@withContext ImportResult.Error("No valid posts found in JSON.")
        }

        val merged = _userPosts.value.toMutableList()
        parsedPosts.forEach { incoming ->
            val existingIdx = merged.indexOfFirst { it.id == incoming.id }
            if (existingIdx >= 0) {
                merged[existingIdx] = incoming
            } else {
                merged.add(0, incoming)
            }
        }
        persistToDisk(merged)
        _userPosts.value = merged
        ImportResult.Success(parsedPosts.size)
    }

    private fun loadFromDisk(): List<PortfolioItem> {
        if (!storageFile.exists()) return emptyList()
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            val root = JSONArray(raw)
            buildList {
                for (i in 0 until root.length()) {
                    val obj = root.optJSONObject(i) ?: continue
                    val item = jsonToItem(obj, emptySet())
                    if (item != null) add(item)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistToDisk(items: List<PortfolioItem>) {
        val array = JSONArray()
        items.forEach { array.put(itemToJson(it)) }
        val tmp = File(storageFile.parentFile, "$FILE_NAME.tmp")
        tmp.writeText(array.toString(2), Charsets.UTF_8)
        if (!tmp.renameTo(storageFile)) {
            storageFile.writeText(array.toString(2), Charsets.UTF_8)
            tmp.delete()
        }
    }

    private fun itemToJson(item: PortfolioItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("title", item.title)
        put("summary", item.summary)
        put("category", item.category.name)
        put("dateIso", item.dateIso)
        put("displayDate", item.displayDate)
        put("readTimeMinutes", item.readTimeMinutes)
        put("featured", item.featured)
        put("clientOrPublication", item.clientOrPublication)
        put("role", item.role)
        put("liveUrl", item.liveUrl)
        if (!item.coverImageUrl.isNullOrBlank()) {
            put("coverImageUrl", item.coverImageUrl)
        }
        put("plateStyle", item.plateStyle.name)
        put("monogram", item.monogram)
        put("tags", JSONArray(item.tags))
        put("isUserCreated", true)
        put("rawMarkdown", item.rawMarkdown ?: MarkdownParser.blocksToMarkdown(item.blocks))

        val blocksArray = JSONArray()
        item.blocks.forEach { block ->
            blocksArray.put(contentBlockToJson(block))
        }
        put("blocks", blocksArray)
    }

    private fun jsonToItem(obj: JSONObject, builtInIds: Set<String>): PortfolioItem? {
        val title = obj.optString("title").trim()
        if (title.isEmpty()) return null

        val rawCategory = obj.optString("category", PortfolioCategory.WRITING.name)
            .trim().uppercase()
        val category = PortfolioCategory.publishable.find {
            it.name == rawCategory || it.displayName.uppercase() == rawCategory
        } ?: PortfolioCategory.WRITING

        val rawDate = obj.optString("dateIso").trim()
        val dateIso = if (MarkdownParser.isValidIsoDate(rawDate)) rawDate else MarkdownParser.todayIso()
        val displayDate = obj.optString("displayDate").trim()
            .ifEmpty { MarkdownParser.formatDisplayDate(dateIso) }

        val rawMarkdown = obj.optString("rawMarkdown").takeIf { it.isNotBlank() }
            ?: obj.optString("body").takeIf { it.isNotBlank() }
            ?: obj.optString("content").takeIf { it.isNotBlank() }

        val parsedBlocks = if (obj.has("blocks")) {
            val blocksJson = obj.optJSONArray("blocks") ?: JSONArray()
            buildList {
                for (i in 0 until blocksJson.length()) {
                    val bObj = blocksJson.optJSONObject(i) ?: continue
                    jsonToContentBlock(bObj)?.let { add(it) }
                }
            }
        } else {
            emptyList()
        }

        val finalBlocks = when {
            parsedBlocks.isNotEmpty() -> parsedBlocks
            rawMarkdown != null -> MarkdownParser.parse(rawMarkdown)
            else -> listOf(ContentBlock.Paragraph(obj.optString("summary")))
        }

        val finalMarkdown = rawMarkdown ?: MarkdownParser.blocksToMarkdown(finalBlocks)

        val readTime = obj.optInt("readTimeMinutes", 0).let {
            if (it > 0) it else MarkdownParser.estimateReadTimeMinutes(finalMarkdown)
        }

        val tagsList = mutableListOf<String>()
        val tagsJson = obj.optJSONArray("tags")
        if (tagsJson != null) {
            for (i in 0 until tagsJson.length()) {
                val t = tagsJson.optString(i).trim()
                if (t.isNotEmpty()) tagsList.add(t)
            }
        }
        if (tagsList.isEmpty()) tagsList.add(category.displayName)

        val plateName = obj.optString("plateStyle")
        val plateStyle = EditorialPlateStyle.entries.find { it.name == plateName }
            ?: MarkdownParser.defaultPlateFor(category)

        val rawId = obj.optString("id").trim()
        val id = when {
            rawId.isEmpty() -> "user_${UUID.randomUUID().toString().take(8)}"
            builtInIds.contains(rawId) -> "import_${UUID.randomUUID().toString().take(8)}"
            else -> rawId
        }

        val coverImageUrl = obj.optString("coverImageUrl").trim().takeIf { it.isNotEmpty() }

        return PortfolioItem(
            id = id,
            title = title,
            summary = obj.optString("summary").trim().ifEmpty { "Editorial dispatch published in Folio." },
            category = category,
            dateIso = dateIso,
            displayDate = displayDate,
            readTimeMinutes = readTime,
            featured = obj.optBoolean("featured", false),
            clientOrPublication = obj.optString("clientOrPublication").trim().ifEmpty { "Folio Dispatch" },
            role = obj.optString("role").trim().ifEmpty { "Author" },
            liveUrl = obj.optString("liveUrl").trim(),
            coverResId = null,
            coverImageUrl = coverImageUrl,
            plateStyle = plateStyle,
            monogram = obj.optString("monogram").trim().ifEmpty { MarkdownParser.deriveMonogram(title) },
            tags = tagsList,
            blocks = finalBlocks,
            isUserCreated = true,
            rawMarkdown = finalMarkdown
        )
    }

    private fun contentBlockToJson(block: ContentBlock): JSONObject = JSONObject().apply {
        when (block) {
            is ContentBlock.Heading -> {
                put("type", "heading")
                put("text", block.text)
            }
            is ContentBlock.Paragraph -> {
                put("type", "paragraph")
                put("text", block.text)
            }
            is ContentBlock.BulletList -> {
                put("type", "bullet_list")
                put("items", JSONArray(block.items))
            }
            is ContentBlock.Callout -> {
                put("type", "callout")
                put("title", block.title)
                put("body", block.body)
            }
            is ContentBlock.Quote -> {
                put("type", "quote")
                put("text", block.text)
                put("attribution", block.attribution)
            }
            is ContentBlock.MetricsGrid -> {
                put("type", "metrics_grid")
                val arr = JSONArray()
                block.metrics.forEach { m ->
                    arr.put(
                        JSONObject().apply {
                            put("value", m.value)
                            put("label", m.label)
                            if (m.context != null) put("context", m.context)
                        }
                    )
                }
                put("metrics", arr)
            }
            is ContentBlock.CodeBlock -> {
                put("type", "code")
                put("language", block.language)
                if (block.caption != null) put("caption", block.caption)
                put("code", block.code)
            }
        }
    }

    private fun jsonToContentBlock(obj: JSONObject): ContentBlock? = when (obj.optString("type")) {
        "heading" -> ContentBlock.Heading(obj.optString("text"))
        "paragraph" -> ContentBlock.Paragraph(obj.optString("text"))
        "bullet_list" -> {
            val arr = obj.optJSONArray("items") ?: JSONArray()
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
            if (items.isNotEmpty()) ContentBlock.BulletList(items) else null
        }
        "callout" -> ContentBlock.Callout(
            title = obj.optString("title", "NOTE"),
            body = obj.optString("body")
        )
        "quote" -> ContentBlock.Quote(
            text = obj.optString("text"),
            attribution = obj.optString("attribution", "Author note")
        )
        "metrics_grid" -> {
            val arr = obj.optJSONArray("metrics") ?: JSONArray()
            val metrics = buildList {
                for (i in 0 until arr.length()) {
                    val mObj = arr.optJSONObject(i) ?: continue
                    add(
                        MetricItem(
                            value = mObj.optString("value"),
                            label = mObj.optString("label"),
                            context = mObj.optString("context").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
            if (metrics.isNotEmpty()) ContentBlock.MetricsGrid(metrics) else null
        }
        "code" -> ContentBlock.CodeBlock(
            language = obj.optString("language", "text"),
            caption = obj.optString("caption").takeIf { it.isNotBlank() },
            code = obj.optString("code")
        )
        else -> null
    }

    companion object {
        private const val FILE_NAME = "folio_user_posts.json"
    }
}
```

### 6.5 `app/src/main/java/com/example/data/MarkdownParser.kt`

````kotlin
package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

/**
 * Lightweight Markdown parser & formatter that maps clean Markdown text directly
 * into Folio's structured [ContentBlock] editorial reader blocks.
 *
 * Supported syntax:
 *  - `#`, `##`, `###` headings
 *  - `- ` or `* ` bullet lists
 *  - `> ` pull quotes (optional trailing `— Attribution` or `—Attribution`)
 *  - `> [!TITLE]` callout boxes
 *  - Fenced code blocks: ```lang ... ```
 *  - Plain paragraphs (separated by blank lines)
 */
object MarkdownParser {

    private val ISO_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }
    private val DISPLAY_FORMAT = SimpleDateFormat("MMM d, yyyy", Locale.US)

    fun todayIso(): String = synchronized(ISO_FORMAT) {
        ISO_FORMAT.format(Date())
    }

    fun isValidIsoDate(value: String): Boolean {
        val trimmed = value.trim()
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) return false
        return synchronized(ISO_FORMAT) {
            runCatching { ISO_FORMAT.parse(trimmed) != null }.getOrDefault(false)
        }
    }

    fun formatDisplayDate(isoDate: String): String = synchronized(ISO_FORMAT) {
        runCatching {
            val parsed = ISO_FORMAT.parse(isoDate.trim()) ?: return isoDate
            DISPLAY_FORMAT.format(parsed)
        }.getOrDefault(isoDate)
    }

    fun estimateReadTimeMinutes(text: String): Int {
        val words = text.trim()
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
        if (words == 0) return 1
        return ceil(words / 200.0).toInt().coerceAtLeast(1)
    }

    fun defaultPlateFor(category: PortfolioCategory): EditorialPlateStyle = when (category) {
        PortfolioCategory.WRITING -> EditorialPlateStyle.RULED_LINES
        PortfolioCategory.MARKETING -> EditorialPlateStyle.PRISM_DIAGONAL
        PortfolioCategory.SCIENCE -> EditorialPlateStyle.CONCENTRIC_ARCS
        PortfolioCategory.TECH -> EditorialPlateStyle.MODULAR_BLOCKS
        PortfolioCategory.DOCUMENTATION -> EditorialPlateStyle.SWISS_GRID
        PortfolioCategory.ALL -> EditorialPlateStyle.RULED_LINES
    }

    fun deriveMonogram(title: String): String {
        val words = title.trim().split(Regex("\\s+")).filter { it.any(Char::isLetterOrDigit) }
        return when {
            words.isEmpty() -> "FL"
            words.size == 1 -> words.first().take(2).uppercase(Locale.US)
            else -> (words[0].first().toString() + words[1].first().toString()).uppercase(Locale.US)
        }
    }

    fun parse(markdown: String): List<ContentBlock> {
        val lines = markdown.replace("\r\n", "\n").split("\n")
        val blocks = mutableListOf<ContentBlock>()
        var i = 0

        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            // Skip blank lines
            if (trimmed.isEmpty()) {
                i++
                continue
            }

            // Fenced code block
            if (trimmed.startsWith("```")) {
                val language = trimmed.removePrefix("```").trim().ifEmpty { "text" }
                val codeLines = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    codeLines.add(lines[i])
                    i++
                }
                if (i < lines.size) i++ // consume closing fence
                val codeText = codeLines.joinToString("\n").trimEnd()
                if (codeText.isNotEmpty()) {
                    blocks.add(
                        ContentBlock.CodeBlock(
                            language = language,
                            code = codeText
                        )
                    )
                }
                continue
            }

            // Heading (#, ##, ###)
            if (trimmed.startsWith("#")) {
                val headingText = trimmed.trimStart('#').trim()
                if (headingText.isNotEmpty()) {
                    blocks.add(ContentBlock.Heading(headingText))
                }
                i++
                continue
            }

            // Blockquote or Callout (> [!TITLE])
            if (trimmed.startsWith(">")) {
                val quoteLines = mutableListOf<String>()
                while (i < lines.size && lines[i].trim().startsWith(">")) {
                    quoteLines.add(lines[i].trim().removePrefix(">").trim())
                    i++
                }
                val first = quoteLines.firstOrNull().orEmpty()
                val calloutMatch = Regex("^\\[!([^\\]]+)](?:\\s+(.*))?$").find(first)
                if (calloutMatch != null) {
                    val calloutTitle = calloutMatch.groupValues[1].trim()
                    val inlineBody = calloutMatch.groupValues[2].trim()
                    val rest = quoteLines.drop(1).filter { it.isNotBlank() }.joinToString(" ")
                    val body = listOf(inlineBody, rest).filter { it.isNotBlank() }.joinToString(" ")
                    blocks.add(
                        ContentBlock.Callout(
                            title = calloutTitle.ifEmpty { "NOTE" },
                            body = body
                        )
                    )
                } else {
                    val joined = quoteLines.filter { it.isNotBlank() }.joinToString(" ")
                    val dashSplit = splitQuoteAttribution(joined)
                    blocks.add(
                        ContentBlock.Quote(
                            text = dashSplit.first,
                            attribution = dashSplit.second
                        )
                    )
                }
                continue
            }

            // Bullet list (- or *)
            if (isBulletLine(trimmed)) {
                val items = mutableListOf<String>()
                while (i < lines.size && isBulletLine(lines[i].trim())) {
                    val entry = lines[i].trim().drop(1).trim()
                    if (entry.isNotEmpty()) items.add(entry)
                    i++
                }
                if (items.isNotEmpty()) {
                    blocks.add(ContentBlock.BulletList(items))
                }
                continue
            }

            // Paragraph — collect consecutive non-special lines
            val paraLines = mutableListOf<String>()
            while (i < lines.size) {
                val current = lines[i].trim()
                if (current.isEmpty() ||
                    current.startsWith("```") ||
                    current.startsWith("#") ||
                    current.startsWith(">") ||
                    isBulletLine(current)
                ) {
                    break
                }
                paraLines.add(current)
                i++
            }
            val paragraph = paraLines.joinToString(" ").trim()
            if (paragraph.isNotEmpty()) {
                blocks.add(ContentBlock.Paragraph(paragraph))
            }
        }

        return blocks
    }

    private fun isBulletLine(trimmed: String): Boolean =
        (trimmed.startsWith("- ") || trimmed.startsWith("* ")) && trimmed.length > 2

    private fun splitQuoteAttribution(text: String): Pair<String, String> {
        val separatorIdx = text.lastIndexOf("—").takeIf { it > 0 }
            ?: text.lastIndexOf("--").takeIf { it > 0 }
        if (separatorIdx != null) {
            val quoteBody = text.substring(0, separatorIdx).trim().trim('"', '“', '”')
            val skipLen = if (text.startsWith("--", separatorIdx)) 2 else 1
            val attribution = text.substring(separatorIdx + skipLen).trim()
            if (quoteBody.isNotEmpty() && attribution.isNotEmpty()) {
                return quoteBody to attribution
            }
        }
        return text.trim('"', '“', '”') to "Author note"
    }

    fun blocksToMarkdown(blocks: List<ContentBlock>): String = buildString {
        blocks.forEachIndexed { idx, block ->
            if (idx > 0) append("\n\n")
            when (block) {
                is ContentBlock.Heading -> append("## ${block.text}")
                is ContentBlock.Paragraph -> append(block.text)
                is ContentBlock.BulletList -> append(block.items.joinToString("\n") { "- $it" })
                is ContentBlock.Callout -> append("> [!${block.title.uppercase(Locale.US)}]\n> ${block.body}")
                is ContentBlock.Quote -> {
                    append("> ${block.text}")
                    if (block.attribution.isNotBlank() && block.attribution != "Author note") {
                        append(" — ${block.attribution}")
                    }
                }
                is ContentBlock.MetricsGrid -> {
                    append(block.metrics.joinToString("\n") { m ->
                        val suffix = m.context?.let { " ($it)" }.orEmpty()
                        "- ${m.value} ${m.label}$suffix"
                    })
                }
                is ContentBlock.CodeBlock -> {
                    append("```${block.language}\n${block.code}\n```")
                }
            }
        }
    }
}
````

### 6.6 `app/src/main/java/com/example/ui/PortfolioViewModel.kt`

```kotlin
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
```

---

## 7. Verification & Tests

Run local JVM / Robolectric tests with:

```bash
./gradlew :app:testDebugUnitTest
```

### `app/src/test/java/com/example/PublishingFlowTest.kt`

````kotlin
package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ContentBlock
import com.example.data.CustomPostStore
import com.example.data.ImportResult
import com.example.data.MarkdownParser
import com.example.data.PortfolioCategory
import com.example.data.PortfolioContentItems
import com.example.data.PortfolioItem
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PublishingFlowTest {

    @Test
    fun `built-in portfolio has 15 entries with 3 per category`() {
        val all = PortfolioContentItems.all
        assertEquals(15, all.size)
        PortfolioCategory.publishable.forEach { category ->
            assertEquals(
                "Expected 3 entries for ${category.displayName}",
                3,
                all.count { it.category == category }
            )
        }
    }

    @Test
    fun `markdown parser maps headings bullets quotes callouts and code`() {
        val md = """
            ## Editorial Systems
            Clear prose compounds over time.

            - First principle
            - Second principle

            > Clarity is kindness. — Folio

            > [!KEY NOTE]
            > Keep sentences honest.

            ```kotlin
            val ready = true
            ```
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertTrue(blocks[0] is ContentBlock.Heading)
        assertTrue(blocks[1] is ContentBlock.Paragraph)
        assertTrue(blocks[2] is ContentBlock.BulletList)
        assertEquals(2, (blocks[2] as ContentBlock.BulletList).items.size)
        val quote = blocks[3] as ContentBlock.Quote
        assertEquals("Folio", quote.attribution)
        val callout = blocks[4] as ContentBlock.Callout
        assertEquals("KEY NOTE", callout.title)
        val code = blocks[5] as ContentBlock.CodeBlock
        assertEquals("kotlin", code.language)
    }

    @Test
    fun `custom post store persists exports imports and deletes`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = CustomPostStore(context)
        val item = PortfolioItem(
            id = "test_post_1",
            title = "Field Notes on API Clarity",
            summary = "A short note on designing readable developer guides.",
            category = PortfolioCategory.DOCUMENTATION,
            dateIso = "2026-12-22",
            displayDate = MarkdownParser.formatDisplayDate("2026-12-22"),
            readTimeMinutes = 3,
            featured = true,
            clientOrPublication = "Folio Dispatch",
            role = "Author",
            liveUrl = "https://example.com/api-clarity",
            coverImageUrl = "https://example.com/cover.jpg",
            monogram = "FN",
            tags = listOf("API", "Docs"),
            blocks = MarkdownParser.parse("## Intro\nReadable docs save hours."),
            isUserCreated = true,
            rawMarkdown = "## Intro\nReadable docs save hours."
        )

        store.upsertPost(item)
        assertTrue(store.userPosts.value.any { it.id == "test_post_1" })

        val exported = store.exportToJson(store.userPosts.value)
        assertTrue(exported.contains("Field Notes on API Clarity"))

        store.deletePost("test_post_1")
        assertTrue(store.userPosts.value.none { it.id == "test_post_1" })

        val result = store.importFromJson(exported)
        assertTrue(result is ImportResult.Success)
        assertEquals(1, (result as ImportResult.Success).importedCount)
        assertTrue(store.userPosts.value.any { it.id == "test_post_1" && it.featured })

        store.deletePost("test_post_1")
    }
}
````
