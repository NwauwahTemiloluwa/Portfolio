package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ContentBlock
import com.example.data.MetricItem
import com.example.ui.theme.FolioThemeExtras
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlayfairDisplayFamily

/**
 * Shared editorial renderer for structured [ContentBlock] elements, used in both
 * the Detail Reader view and the Compose / Editor live preview.
 */
@Composable
fun EditorialContentBlock(
    block: ContentBlock,
    accent: Color,
    onCodeCopied: () -> Unit = {}
) {
    val context = LocalContext.current
    when (block) {
        is ContentBlock.Heading -> {
            Text(
                text = block.text,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        is ContentBlock.Paragraph -> {
            Text(
                text = block.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 27.sp
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.90f)
            )
        }

        is ContentBlock.BulletList -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(start = 4.dp)
            ) {
                block.items.forEach { entry ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = entry,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 25.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.90f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        is ContentBlock.Callout -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(
                    alpha = if (FolioThemeExtras.colors.isDark) 0.14f else 0.08f
                ),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(accent)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = block.title.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = block.body,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        is ContentBlock.Quote -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .fillMaxHeight()
                            .background(accent)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "“${block.text}”",
                            fontFamily = PlayfairDisplayFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "— ${block.attribution}",
                            style = MaterialTheme.typography.labelMedium,
                            color = FolioThemeExtras.colors.inkTertiary
                        )
                    }
                }
            }
        }

        is ContentBlock.MetricsGrid -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_key_outcomes).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = FolioThemeExtras.colors.inkTertiary
                )
                val rows = block.metrics.chunked(2)
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { metric ->
                            MetricCard(
                                metric = metric,
                                accent = accent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        is ContentBlock.CodeBlock -> {
            CodeSpecCard(
                block = block,
                onCopy = {
                    FolioActions.copyToClipboard(context, block.language, block.code)
                    onCodeCopied()
                }
            )
        }
    }
}

@Composable
private fun MetricCard(
    metric: MetricItem,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FolioThemeExtras.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = metric.value,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metric.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (metric.context != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = metric.context,
                    style = MaterialTheme.typography.labelSmall,
                    color = FolioThemeExtras.colors.inkTertiary
                )
            }
        }
    }
}

@Composable
private fun CodeSpecCard(
    block: ContentBlock.CodeBlock,
    onCopy: () -> Unit
) {
    val colors = FolioThemeExtras.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.codeBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = block.language.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.codeText.copy(alpha = 0.65f)
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy_code),
                        tint = colors.codeText.copy(alpha = 0.78f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = block.code,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = colors.codeText,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            )
            if (block.caption != null) {
                Text(
                    text = block.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.codeText.copy(alpha = 0.55f),
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                )
            }
        }
    }
}
