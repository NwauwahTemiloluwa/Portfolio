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
