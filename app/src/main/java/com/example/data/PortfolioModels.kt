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
