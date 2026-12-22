package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ContentBlock
import com.example.data.CustomPostStore
import com.example.data.ImportResult
import com.example.data.MarkdownParser
import com.example.data.PortfolioCategory
import com.example.data.PortfolioContentItems
import com.example.data.PortfolioData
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
    fun `placeholder portfolio entries are removed`() {
        assertTrue(PortfolioContentItems.all.isEmpty())
    }

    @Test
    fun `author profile and about sections use real details`() {
        val profile = PortfolioData.authorProfile
        assertEquals("Oduagu Temiloluwa Nwauwah", profile.fullName)
        assertEquals("nwauwahtemiloluwa@gmail.com", profile.email)
        assertEquals("", profile.mastheadTag)
        assertEquals(2, profile.socialLinks.size)
        assertEquals(5, profile.skillGroups.size)
        assertEquals(3, profile.timeline.size)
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
            clientOrPublication = "Temiloluwa Nwauwah",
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
