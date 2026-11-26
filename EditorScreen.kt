package com.postcraft.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Segment
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.ContentCopy
import androidx.compose.material3.icons.filled.Delete
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.FormatBold
import androidx.compose.material3.icons.filled.FormatItalic
import androidx.compose.material3.icons.filled.FormatListBulleted
import androidx.compose.material3.icons.filled.FormatQuote
import androidx.compose.material3.icons.filled.Image
import androidx.compose.material3.icons.filled.Palette
import androidx.compose.material3.icons.filled.Save
import androidx.compose.material3.icons.filled.Share
import androidx.compose.material3.icons.filled.TextFields
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toDp
import com.postcraft.app.R
import com.postcraft.app.model.Alignment
import com.postcraft.app.model.BackgroundType
import com.postcraft.app.model.Direction
import com.postcraft.app.model.Platform
import com.postcraft.app.model.Post
import com.postcraft.app.model.TemplateStyle
import com.postcraft.app.ui.components.CharCountIndicator
import com.postcraft.app.ui.components.PostCraftAppBar
import com.postcraft.app.ui.components.PlatformSelector
import com.postcraft.app.ui.theme.PostCraftTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun EditorScreen(
    post: Post,
    onPostChange: (Post) -> Unit,
    onSave: () -> Unit,
    onExportImage: () -> Unit,
    onExportText: () -> Unit,
    onCopyToClipboard: () -> Unit,
    showCharCount: Boolean = true,
    showWordCount: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = PostCraftTheme.colorScheme
    val context = LocalContext.current
    val style = post.style

    // Focus requester for the text field
    val focusRequester = remember { FocusRequester() }

    // Local state for text input
    var content by remember { mutableStateOf(post.content) }
    var title by remember { mutableStateOf(post.title) }
    var markdownContent by remember { mutableStateOf(post.markdownContent) }

    // Update parent when content changes
    LaunchedEffect(content, title, markdownContent) {
        onPostChange(post.copyWith(
            content = content,
            title = title,
            markdownContent = markdownContent
        ))
    }

    // Direction for RTL/LTR
    val textDirection = if (style.direction == Direction.RTL) TextDirection.Rtl else TextDirection.Ltr
    val textAlign = when (style.alignment) {
        Alignment.CENTER -> TextAlign.Center
        Alignment.END -> if (style.direction == Direction.RTL) TextAlign.Start else TextAlign.End
        else -> if (style.direction == Direction.RTL) TextAlign.End else TextAlign.Start
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Top App Bar
        PostCraftAppBar(
            title = if (post.id == 0) "منشور جديد" else post.title.ifBlank { "منشور" },
            showBack = true,
            onBack = { /* handled by parent */ },
            actions = {
                // Preview toggle
                IconButton(onClick = { /* TODO: show preview */ }) {
                    Icon(Icons.Default.RemoveRedEye, contentDescription = "معاينة", tint = colors.onSurface)
                }
                // Save
                IconButton(onClick = onSave) {
                    Icon(Icons.Default.Save, contentDescription = "حفظ", tint = colors.primary)
                }
                // More options
                androidx.compose.material3.MenuAnchor { anchor ->
                    IconButton(onClick = { anchor.open() }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "خيارات", tint = colors.onSurface)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = anchor.isOpen,
                        onDismissRequest = { anchor.close() }
                    ) {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("تصدير كصورة", style = androidx.compose.material3.Typography.bodyMedium) },
                            onClick = { anchor.close(); onExportImage() },
                            leadingIcon = { Icon(Icons.Default.Image, tint = colors.primary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("تصدير كنص", style = androidx.compose.material3.Typography.bodyMedium) },
                            onClick = { anchor.close(); onExportText() },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, tint = colors.primary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("نسخ كنص عادي", style = androidx.compose.material3.Typography.bodyMedium) },
                            onClick = { anchor.close(); onCopyToClipboard() },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, tint = colors.primary) }
                        )
                    }
                }
            }
        )

        // Platform selector & char count
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PlatformSelector(
                selectedPlatform = post.platform,
                onPlatformChange = { platform ->
                    onPostChange(post.copyWith(
                        platform = platform,
                        customCharLimit = if (platform == Platform.CUSTOM) post.customCharLimit else platform.charLimit
                    ))
                }
            )
            if (showCharCount) {
                CharCountIndicator(
                    current = content.length,
                    limit = post.effectiveCharLimit,
                    showWarning = true
                )
            }
        }

        Divider(color = colors.outlineVariant, thickness = 0.5.dp)

        // Main editor area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title field
            TextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("عنوان المنشور (اختياري)", color = colors.onSurfaceVariant.copy(alpha = 0.5f)) },
                singleLine = true,
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default,
                colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                    containerColor = colors.surfaceContainer,
                    focusedContainerColor = colors.surfaceContainerHigh,
                    cursorColor = colors.primary
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Content editor with template styling
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(style.backgroundColor.toColor())
                    .clip(RoundedCornerShape(16.dp))
                    .padding(style.paddingDp.dp)
            ) {
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester)
                        .padding(8.dp),
                    placeholder = { Text("اكتب هنا…", color = style.textColor.toColor().copy(alpha = 0.4f)) },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = style.fontSizeSp.sp,
                        lineHeight = (style.fontSizeSp * style.lineSpacingMultiplier).sp,
                        color = style.textColor.toColor(),
                        textAlign = textAlign,
                        textDirection = textDirection,
                        fontWeight = FontWeight.Normal
                    ),
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Newline
                    ),
                    maxLines = Int.MAX_VALUE,
                    minLines = 10,
                    singleLine = false,
                    colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        cursorColor = style.textColor.toColor(),
                        placeholderColor = style.textColor.toColor().copy(alpha = 0.4f),
                        textColor = style.textColor.toColor(),
                        disabledTextColor = style.textColor.toColor().copy(alpha = 0.6f)
                    ),
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                )
            }

            // Bottom toolbar
            EditorToolbar(
                post = post,
                onStyleChange = { newStyle ->
                    onPostChange(post.copyWith(style = newStyle))
                }
            )
        }
    }
}

@Composable
fun EditorToolbar(
    post: Post,
    onStyleChange: (TemplateStyle) -> Unit
) {
    val colors = PostCraftTheme.colorScheme
    val style = post.style

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
    ) {
        items(editorActions) { action ->
            IconButton(
                onClick = { action.onClick(post, onStyleChange) },
                enabled = action.enabled(post),
                colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(
                    containerColor = if (action.isActive(post)) colors.primaryContainer else colors.surfaceContainer,
                    contentColor = if (action.isActive(post)) colors.onPrimaryContainer else colors.onSurfaceVariant
                )
            ) {
                Icon(action.icon, contentDescription = action.label, tint = if (action.isActive(post)) colors.onPrimaryContainer else colors.onSurfaceVariant)
            }
        }
    }
}

data class EditorAction(
    val label: String,
    val icon: ImageVector,
    val isActive: (Post) -> Boolean = { false },
    val enabled: (Post) -> Boolean = { true },
    val onClick: (Post, (TemplateStyle) -> Unit) -> Unit
)

val editorActions = listOf(
    EditorAction(
        label = "قوالب",
        icon = Icons.Default.Palette,
        onClick = { post, onStyleChange -> /* TODO: show template picker */ }
    ),
    EditorAction(
        label = "محاذاة",
        icon = Icons.Default.FormatAlignCenter,
        isActive = { it.style.alignment == Alignment.CENTER },
        onClick = { post, onStyleChange ->
            val newAlignment = when (post.style.alignment) {
                Alignment.START -> Alignment.CENTER
                Alignment.CENTER -> Alignment.END
                Alignment.END -> Alignment.START
            }
            onStyleChange(post.style.copy(alignment = newAlignment))
        }
    ),
    EditorAction(
        label = "اتجاه",
        icon = Icons.Default.TextRotationDown,
        isActive = { it.style.direction == Direction.RTL },
        onClick = { post, onStyleChange ->
            onStyleChange(post.style.copy(direction = if (post.style.direction == Direction.RTL) Direction.LTR else Direction.RTL))
        }
    ),
    EditorAction(
        label = "حجم الخط",
        icon = Icons.Default.FormatSize,
        onClick = { post, onStyleChange -> /* TODO: show font size picker */ }
    ),
    EditorAction(
        label = "تباعد",
        icon = Icons.Default.FormatIndentIncrease,
        onClick = { post, onStyleChange -> /* TODO: show line spacing picker */ }
    ),
    EditorAction(
        label = "خلفية",
        icon = Icons.Default.FormatColorFill,
        onClick = { post, onStyleChange -> /* TODO: show background picker */ }
    ),
    EditorAction(
        label = "نص عريض",
        icon = Icons.Default.FormatBold,
        onClick = { post, onStyleChange -> /* TODO: apply bold to selection */ }
    ),
    EditorAction(
        label = "مائل",
        icon = Icons.Default.FormatItalic,
        onClick = { post, onStyleChange -> /* TODO: apply italic to selection */ }
    ),
    EditorAction(
        label = "اقتباس",
        icon = Icons.Default.FormatQuote,
        onClick = { post, onStyleChange -> /* TODO: apply quote style */ }
    ),
    EditorAction(
        label = "قائمة",
        icon = Icons.Default.FormatListBulleted,
        onClick = { post, onStyleChange -> /* TODO: apply list style */ }
    )
)

// Helper extensions
inline fun String.ifBlank(block: () -> String): String = if (isBlank()) block() else this