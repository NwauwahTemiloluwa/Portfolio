package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.EditorialPlateStyle
import com.example.data.PortfolioCategory
import com.example.data.PortfolioItem
import com.example.ui.theme.FolioThemeExtras
import com.example.ui.theme.PlayfairDisplayFamily

/**
 * Displays a bundled editorial photograph, a remote Cover Image URL (via Coil),
 * or a bespoke geometric Canvas cover plate as fallback.
 */
@Composable
fun EditorialCoverArt(
    item: PortfolioItem,
    modifier: Modifier = Modifier,
    showMonogram: Boolean = true,
    compact: Boolean = false
) {
    val colors = FolioThemeExtras.colors
    val accent = item.category.accentColor(colors)
    val baseBg = if (colors.isDark) {
        accent.copy(alpha = 0.14f)
    } else {
        accent.copy(alpha = 0.08f)
    }
    var remoteLoadFailed by remember(item.coverImageUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (item.coverResId != null) {
            Image(
                painter = painterResource(id = item.coverResId),
                contentDescription = stringResource(R.string.cd_cover_art, item.title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom scrim for visual grounding without washing out art
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.12f)
                            )
                        )
                    )
            )
        } else if (!item.coverImageUrl.isNullOrBlank() && !remoteLoadFailed) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.coverImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(R.string.cd_cover_art, item.title),
                contentScale = ContentScale.Crop,
                onError = { remoteLoadFailed = true },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.14f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseBg)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val lineColor = accent.copy(alpha = if (colors.isDark) 0.28f else 0.22f)
                    val strongColor = accent.copy(alpha = if (colors.isDark) 0.42f else 0.34f)
                    when (item.plateStyle) {
                        EditorialPlateStyle.RULED_LINES -> {
                            val step = h / 7f
                            for (i in 1..6) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(w * 0.1f, step * i),
                                    end = Offset(w * 0.9f, step * i),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            drawRect(
                                color = strongColor,
                                topLeft = Offset(w * 0.1f, h * 0.22f),
                                size = Size(w * 0.18f, 3.dp.toPx())
                            )
                        }

                        EditorialPlateStyle.CONCENTRIC_ARCS -> {
                            val center = Offset(w * 0.85f, h * 0.85f)
                            listOf(0.32f, 0.54f, 0.76f, 0.98f).forEachIndexed { idx, factor ->
                                drawCircle(
                                    color = if (idx == 0) strongColor else lineColor,
                                    radius = minOf(w, h) * factor,
                                    center = center,
                                    style = Stroke(width = if (idx == 0) 2.dp.toPx() else 1.dp.toPx())
                                )
                            }
                        }

                        EditorialPlateStyle.SWISS_GRID -> {
                            val cols = 4
                            val rows = 3
                            for (c in 1 until cols) {
                                val x = w * c / cols
                                drawLine(
                                    color = lineColor,
                                    start = Offset(x, 0f),
                                    end = Offset(x, h),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            for (r in 1 until rows) {
                                val y = h * r / rows
                                drawLine(
                                    color = lineColor,
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            drawRect(
                                color = strongColor,
                                topLeft = Offset(w * 0.5f, 0f),
                                size = Size(w * 0.25f, h / 3f)
                            )
                        }

                        EditorialPlateStyle.PRISM_DIAGONAL -> {
                            val path = Path().apply {
                                moveTo(w * 0.22f, h)
                                lineTo(w * 0.56f, 0f)
                                lineTo(w * 0.86f, h)
                                close()
                            }
                            drawPath(path = path, color = lineColor)
                            drawLine(
                                color = strongColor,
                                start = Offset(0f, h * 0.65f),
                                end = Offset(w, h * 0.28f),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }

                        EditorialPlateStyle.MODULAR_BLOCKS -> {
                            val pad = w * 0.12f
                            val blockW = w * 0.28f
                            val blockH = h * 0.24f
                            drawRoundRect(
                                color = strongColor,
                                topLeft = Offset(pad, h * 0.22f),
                                size = Size(blockW, blockH)
                            )
                            drawRoundRect(
                                color = lineColor,
                                topLeft = Offset(pad + blockW + w * 0.06f, h * 0.22f),
                                size = Size(blockW * 1.1f, blockH)
                            )
                            drawRoundRect(
                                color = lineColor,
                                topLeft = Offset(pad, h * 0.54f),
                                size = Size(blockW * 1.6f, blockH)
                            )
                        }
                    }
                }
                if (showMonogram) {
                    Text(
                        text = item.monogram,
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 24.sp else 44.sp,
                        color = accent,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(if (compact) 8.dp else 16.dp)
                    )
                }
                if (!compact) {
                    Text(
                        text = item.category.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryTag(
    category: PortfolioCategory,
    modifier: Modifier = Modifier
) {
    val accent = category.accentColor(FolioThemeExtras.colors)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = category.displayName.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CategoryFilterRow(
    selectedCategory: PortfolioCategory,
    onSelect: (PortfolioCategory) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp)
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PortfolioCategory.filterTabs, key = { it.name }) { category ->
            val selected = category == selectedCategory
            val accent = category.accentColor(FolioThemeExtras.colors)
            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                animationSpec = tween(180),
                label = "chipBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(180),
                label = "chipText"
            )
            val borderColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                FolioThemeExtras.colors.hairline
            }

            // Use a 48.dp touch-target container wrapping the compact editorial pill visual
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .testTag("filter_chip_${category.name.lowercase()}")
                    .clip(CircleShape)
                    .clickable { onSelect(category) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bgColor)
                        .border(1.dp, borderColor, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (category != PortfolioCategory.ALL) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    else accent
                                )
                        )
                    }
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun BookmarkIconButton(
    isBookmarked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "bookmark_button"
) {
    val contentDesc = if (isBookmarked) {
        stringResource(R.string.action_remove_bookmark)
    } else {
        stringResource(R.string.action_add_bookmark)
    }
    IconButton(
        onClick = onToggle,
        modifier = modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = contentDesc,
            tint = if (isBookmarked) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun FeaturedCarouselCard(
    item: PortfolioItem,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(304.dp)
            .testTag("featured_card_${item.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            EditorialCoverArt(
                item = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryTag(category = item.category)
                Text(
                    text = "${item.readTimeMinutes} MIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = FolioThemeExtras.colors.inkTertiary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.displayDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = FolioThemeExtras.colors.inkTertiary
                )
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onToggle = onToggleBookmark,
                    testTag = "bookmark_featured_${item.id}"
                )
            }
        }
    }
}

@Composable
fun PortfolioListCard(
    item: PortfolioItem,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("portfolio_card_${item.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    CategoryTag(category = item.category)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 18.sp,
                            lineHeight = 23.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                EditorialCoverArt(
                    item = item,
                    compact = true,
                    modifier = Modifier.size(82.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.displayDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = FolioThemeExtras.colors.inkTertiary
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = FolioThemeExtras.colors.inkTertiary
                    )
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = FolioThemeExtras.colors.inkTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${item.readTimeMinutes} min read",
                        style = MaterialTheme.typography.labelSmall,
                        color = FolioThemeExtras.colors.inkTertiary
                    )
                }
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onToggle = onToggleBookmark,
                    testTag = "bookmark_card_${item.id}"
                )
            }
        }
    }
}

@Composable
fun PortfolioGridCard(
    item: PortfolioItem,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("portfolio_grid_card_${item.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            EditorialCoverArt(
                item = item,
                compact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            CategoryTag(category = item.category)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.readTimeMinutes}m · ${item.displayDate.substringBefore(",")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FolioThemeExtras.colors.inkTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onToggle = onToggleBookmark,
                    testTag = "bookmark_grid_${item.id}"
                )
            }
        }
    }
}

@Composable
fun EditorialDivider(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 20.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .height(1.dp)
            .background(FolioThemeExtras.colors.hairline)
    )
}
