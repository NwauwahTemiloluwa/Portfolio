package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PortfolioCategory
import com.example.ui.PortfolioUiState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.EditorialDivider
import com.example.ui.components.FeaturedCarouselCard
import com.example.ui.components.FolioActions
import com.example.ui.components.PortfolioListCard
import com.example.ui.theme.FolioThemeExtras

@Composable
fun HomeScreen(
    state: PortfolioUiState,
    onItemClick: (String) -> Unit,
    onCategorySelected: (PortfolioCategory) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onViewArchive: (PortfolioCategory) -> Unit,
    onToggleTheme: () -> Unit,
    onNewPost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = FolioThemeExtras.colors.isDark
    val dispatches = state.homeDispatches

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Masthead, + New Post & Theme Toggle
        item(key = "masthead") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = if (state.profile.mastheadTag.isBlank()) {
                    Arrangement.End
                } else {
                    Arrangement.SpaceBetween
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.profile.mastheadTag.isNotBlank()) {
                    Text(
                        text = state.profile.mastheadTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = FolioThemeExtras.colors.inkTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_new_post_button")
                            .clip(CircleShape)
                            .clickable(onClick = onNewPost),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_new_post),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.action_toggle_theme),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Hero Header
        item(key = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = state.profile.avatarResId),
                        contentDescription = stringResource(R.string.cd_portrait),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, FolioThemeExtras.colors.hairline, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.profile.fullName,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FolioThemeExtras.colors.accentScience.copy(alpha = 0.09f),
                    border = BorderStroke(
                        1.dp,
                        FolioThemeExtras.colors.accentScience.copy(alpha = 0.22f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(FolioThemeExtras.colors.accentScience)
                        )
                        Text(
                            text = state.profile.availability,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = state.profile.shortBio,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Quick links row: Email, LinkedIn, X/Twitter
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "quick_email") {
                        QuickLinkPill(
                            label = "Email",
                            icon = Icons.Outlined.Email,
                            highlighted = true,
                            testTag = "quick_link_email",
                            onClick = { FolioActions.sendEmail(context, state.profile.email) }
                        )
                    }
                    items(state.profile.socialLinks, key = { it.id }) { link ->
                        QuickLinkPill(
                            label = if (link.id == "x") "X" else link.label,
                            icon = socialIconFor(link.id),
                            highlighted = false,
                            testTag = "quick_link_${link.id}",
                            onClick = { FolioActions.openExternalUrl(context, link.url) }
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            EditorialDivider()
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Featured Work Carousel (only rendered when at least one post is featured)
        if (state.featuredItems.isNotEmpty()) {
            item(key = "featured_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_featured),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.featuredItems.size} SELECTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = FolioThemeExtras.colors.inkTertiary
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "featured_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(state.featuredItems, key = { "feat_${it.id}" }) { item ->
                        FeaturedCarouselCard(
                            item = item,
                            isBookmarked = state.bookmarkedIds.contains(item.id),
                            onClick = { onItemClick(item.id) },
                            onToggleBookmark = { onToggleBookmark(item.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(26.dp))
            }
        }

        // Category Filter Chips
        item(key = "category_chips_header") {
            CategoryFilterRow(
                selectedCategory = state.homeCategory,
                onSelect = onCategorySelected
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Latest Dispatches Header
        item(key = "dispatches_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.homeCategory == PortfolioCategory.ALL) {
                        stringResource(R.string.section_selected)
                    } else {
                        state.homeCategory.displayName
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_view_archive_button")
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onViewArchive(state.homeCategory) }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_see_all),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (dispatches.isEmpty()) {
            item(key = "home_empty_state") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (state.allItems.isEmpty()) {
                                stringResource(R.string.empty_home_title)
                            } else {
                                "No posts in ${state.homeCategory.displayName} yet"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.empty_home_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_empty_new_post_button")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onNewPost)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_new_post),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(dispatches.take(6), key = { it.id }) { item ->
                PortfolioListCard(
                    item = item,
                    isBookmarked = state.bookmarkedIds.contains(item.id),
                    onClick = { onItemClick(item.id) },
                    onToggleBookmark = { onToggleBookmark(item.id) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickLinkPill(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                1.dp,
                if (highlighted) MaterialTheme.colorScheme.primary else FolioThemeExtras.colors.hairline
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1
                )
            }
        }
    }
}

internal fun socialIconFor(id: String): ImageVector = when (id) {
    "linkedin" -> Icons.Outlined.WorkOutline
    "x" -> Icons.Outlined.Public
    "github" -> Icons.Outlined.Code
    "medium" -> Icons.Outlined.Article
    else -> Icons.Outlined.Link
}
