package com.example.data

import com.example.R

/**
 * Author profile and portfolio source for Oduagu Temiloluwa Nwauwah.
 */
object PortfolioData {

    val authorProfile = AuthorProfile(
        fullName = "Oduagu Temiloluwa Nwauwah",
        firstName = "Temiloluwa",
        mastheadTag = "",
        shortBio = "Content Writer and Marketing Associate, with 4+ years experience in brand storytelling, fiction writing and content marketing.",
        fullBio = listOf(
            "Temiloluwa Nwauwah is an amateur content and growth marketer with 4+ years of experience writing for fashion, growth, marketing, and technology. I have written over 50 authoritative articles (some under NDA) and have undertaken multiple courses on marketing, positioning, analytics, tracking, and customer lifecycle marketing.",
            "My content has helped buyers all over the world locate products in Nigeria and Africa. I have also helped Project Managers and Growth Operators position themselves as thought and growth leaders in their field through review and editing of LinkedIn posts.",
            "Temiloluwa Nwauwah is capable of writing amazing content in marketing, science, tech, and artificial intelligence. I am extremely versatile, and you never know what I’m capable of till you request a test article.",
            "Beyond writing, I’m extremely agentic and have helped budding writers with editing and reviewing articles. I have contributed to heavy content projects, and when I am not writing or reviewing content, I am upskilling and learning new stuff on the internet."
        ),
        location = "Nigeria · Available worldwide",
        availability = "Available to work on challenging projects and opportunities as they relate to Content Marketing and Academic Research",
        email = "nwauwahtemiloluwa@gmail.com",
        avatarResId = R.drawable.img_editorial_portrait,
        socialLinks = listOf(
            SocialLink(
                id = "linkedin",
                label = "LinkedIn",
                handle = "/in/temiloluwa-nwauwah",
                url = "https://www.linkedin.com/in/temiloluwa-nwauwah"
            ),
            SocialLink(
                id = "x",
                label = "X / Twitter",
                handle = "@TNwauwah",
                url = "https://x.com/TNwauwah"
            )
        ),
        skillGroups = listOf(
            SkillGroup(
                domain = "Writing",
                category = PortfolioCategory.WRITING,
                skills = listOf(
                    "Research",
                    "Creative writing",
                    "Content Writing",
                    "Fiction Writing",
                    "Reporting"
                )
            ),
            SkillGroup(
                domain = "Marketing",
                category = PortfolioCategory.MARKETING,
                skills = listOf(
                    "Content Marketing",
                    "GA4",
                    "Positioning",
                    "SEO",
                    "GEO"
                )
            ),
            SkillGroup(
                domain = "Science",
                category = PortfolioCategory.SCIENCE,
                skills = listOf(
                    "Research",
                    "Intuition",
                    "Reasoning",
                    "Clarity",
                    "Logic"
                )
            ),
            SkillGroup(
                domain = "Tech",
                category = PortfolioCategory.TECH,
                skills = listOf(
                    "Plain Language Editing",
                    "UX Writing"
                )
            ),
            SkillGroup(
                domain = "Documentation",
                category = PortfolioCategory.DOCUMENTATION,
                skills = listOf(
                    "Peer review"
                )
            )
        ),
        timeline = listOf(
            TimelineHighlight(
                year = "February 2022 – July 2022",
                title = "Content Writer",
                organization = "Promavin Couture",
                description = "Premium fashion content, 5 days a week."
            ),
            TimelineHighlight(
                year = "July 2024 – Present",
                title = "Content Writer & Publisher",
                organization = "GrowthHackers Africa (Volunteer) ⨯ Dara of Growth",
                description = "Content (Blogs, recaps, Job descriptions and Email) writing and review. Social media management and online webinar organisation."
            ),
            TimelineHighlight(
                year = "August 2026 – December 2026",
                title = "Community Management",
                organization = "Mobility Nigeria",
                description = "Creative writing and strategy, email marketing and community engagement on social media."
            )
        )
    )

    val items: List<PortfolioItem>
        get() = PortfolioContentItems.all
}
