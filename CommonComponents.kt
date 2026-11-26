package com.postcraft.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.Close
import androidx.compose.material3.icons.filled.ContentCopy
import androidx.compose.material3.icons.filled.Delete
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.Image
import androidx.compose.material3.icons.filled.MoreVert
import androidx.compose.material3.icons.filled.Save
import androidx.compose.material3.icons.filled.Search
import androidx.compose.material3.icons.filled.Settings
import androidx.compose.material3.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toDp
import com.postcraft.app.R
import com.postcraft.app.ui.theme.PostCraftTheme

@Composable
fun PostCraftAppBar(
    title: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    actions: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = colors.onSurface)
            }
        }
        Text(
            text = title,
            style = androidx.compose.material3.Typography.titleLarge,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            actions()
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    var text by remember { mutableStateOf(query) }
    androidx.compose.material3.TextField(
        value = text,
        onValueChange = { newText ->
            text = newText
            onQueryChange(newText)
        },
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 16.dp),
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = colors.onSurfaceVariant) },
        trailingIcon = {
            if (text.isNotBlank()) {
                IconButton(onClick = { text = ""; onClear() }) {
                    Icon(Icons.Default.Close, contentDescription = "مسح", tint = colors.onSurfaceVariant)
                }
            }
        },
        singleLine = true,
        placeholder = { Text("بحث في المنشورات…", color = colors.onSurfaceVariant.copy(alpha = 0.6f)) },
        colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
            containerColor = colors.surfaceContainer,
            focusedContainerColor = colors.surfaceContainerHigh,
            cursorColor = colors.primary,
            placeholderColor = colors.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    )
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        arrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.onSurfaceVariant.copy(alpha = 0.4f), size = 80.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = androidx.compose.material3.Typography.headlineSmall, color = colors.onSurface, textAlign = TextAlign.Center)
            Text(subtitle, style = androidx.compose.material3.Typography.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (actionText != null && onAction != null) {
            androidx.compose.material3.FilledButton(onClick = onAction) {
                Text(actionText, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun PostCard(
    post: com.postcraft.app.model.Post,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    val style = post.style
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(style.backgroundColor.toColor())
            .clickable(onClick = onClick),
        onLongClick = onLongClick,
        colors = CardDefaults.cardColors(
            containerColor = style.backgroundColor.toColor(),
            contentColor = style.textColor.toColor()
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = if (style.alignment == com.postcraft.app.model.Alignment.CENTER) Alignment.CenterHorizontally
            else if (style.alignment == com.postcraft.app.model.Alignment.END) Alignment.End
            else Alignment.Start
        ) {
            // Title or first line of content
            if (post.title.isNotBlank()) {
                Text(
                    text = post.title,
                    style = androidx.compose.material3.Typography.titleMedium,
                    color = style.textColor.toColor(),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            }
            // Content preview
            Text(
                text = post.content.take(120) + if (post.content.length > 120) "…" else "",
                style = androidx.compose.material3.Typography.bodyMedium,
                color = style.textColor.toColor().copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (style.direction == com.postcraft.app.model.Direction.RTL) TextAlign.Right else TextAlign.Left
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            // Bottom info row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Platform badge
                    if (post.platform != com.postcraft.app.model.Platform.CUSTOM) {
                        androidx.compose.material3.Text(
                            text = post.platform.displayName,
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = colors.primaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    // Char count
                    if (post.charCount > 0) {
                        androidx.compose.material3.Text(
                            text = "${post.charCount} حرف",
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = if (post.isOverLimit) colors.error else colors.onSurfaceVariant
                        )
                    }
                    // Draft indicator
                    if (post.isDraft) {
                        androidx.compose.material3.Text(
                            text = "مسودة",
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = colors.warning,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                // Menu button
                onMenuClick?.let {
                    IconButton(onClick = it) {
                        Icon(Icons.Default.MoreVert, contentDescription = "خيارات", tint = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// Extension to convert Int color to Compose Color
fun Int.toColor(): Color = Color(this)

@Composable
fun CharCountIndicator(
    current: Int,
    limit: Int,
    showWarning: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    val progress = if (limit > 0) (current.toFloat() / limit).coerceIn(0f, 1f) else 0f
    val isOver = current > limit
    val isNear = !isOver && progress > 0.85f

    val indicatorColor = when {
        isOver -> colors.error
        isNear && showWarning -> colors.warning
        else -> colors.primary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress bar
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(colors.surfaceContainerHigh)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .width(progress * 100.percent)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor)
                    .animateContentSize()
            )
        }
        // Count text
        Text(
            text = "$current / $limit حرف",
            style = androidx.compose.material3.Typography.labelSmall,
            color = indicatorColor,
            fontWeight = if (isOver || isNear) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun PlatformSelector(
    selectedPlatform: com.postcraft.app.model.Platform,
    onPlatformChange: (com.postcraft.app.model.Platform) -> Unit,
    modifier: Modifier = Modifier
) {
    val platforms = com.postcraft.app.model.Platform.values()
    androidx.compose.material3.SegmentedButton(
        selected = { platforms.indexOf(selectedPlatform) },
        onClick = { index -> onPlatformChange(platforms[index]) },
        modifier = modifier.fillMaxWidth(),
        singleChoice = true
    ) {
        platforms.forEachIndexed { index, platform ->
            androidx.compose.material3.Segment(
                label = { Text(platform.displayName, style = androidx.compose.material3.Typography.labelSmall) },
                selected = index == platforms.indexOf(selectedPlatform),
                modifier = Modifier.weight(1f)
            )
        }
    }
}