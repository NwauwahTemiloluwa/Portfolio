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
            clientOrPublication = obj.optString("clientOrPublication").trim().ifEmpty { "Temiloluwa Nwauwah" },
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
