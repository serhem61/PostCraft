package com.postcraft.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.FilledButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.Check
import androidx.compose.material3.icons.filled.Close
import androidx.compose.material3.icons.filled.Palette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.postcraft.app.R
import com.postcraft.app.model.TemplateStyle
import com.postcraft.app.ui.components.PostCraftAppBar
import com.postcraft.app.ui.theme.PostCraftTheme

@Composable
fun TemplatePickerScreen(
    currentStyle: TemplateStyle,
    onStyleSelect: (TemplateStyle) -> Unit,
    onClose: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme
    val presets = TemplateStyle.presets

    Column(
        modifier = modifier.fillMaxSize().background(colors.background),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // App Bar
        PostCraftAppBar(
            title = "اختر قالباً",
            showBack = true,
            onBack = onClose,
            actions = {}
        )

        Divider(color = colors.outlineVariant, thickness = 0.5.dp)

        // Presets grid
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(presets) { preset ->
                TemplatePresetCard(
                    preset = preset,
                    isSelected = isStyleSimilar(currentStyle, preset),
                    onClick = { onStyleSelect(preset) }
                )
            }
        }
    }
}

@Composable
fun TemplatePresetCard(
    preset: TemplateStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(preset.backgroundColor.toColor())
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = preset.backgroundColor.toColor(),
            contentColor = preset.textColor.toColor()
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
        border = if (isSelected) androidx.compose.ui.graphics.BorderStroke(2.dp, colors.primary) else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = if (preset.alignment == com.postcraft.app.model.Alignment.CENTER) Alignment.Center
            else if (preset.alignment == com.postcraft.app.model.Alignment.END) Alignment.End
            else Alignment.Start
        ) {
            Column(
                horizontalAlignment = if (preset.alignment == com.postcraft.app.model.Alignment.CENTER) Alignment.CenterHorizontally
                else if (preset.alignment == com.postcraft.app.model.Alignment.END) Alignment.End
                else Alignment.Start
            ) {
                // Sample text
                Text(
                    text = "هذا نص تجريبي للقالب\nيمكنك كتابة منشورك هنا",
                    fontSize = preset.fontSizeSp.sp,
                    lineHeight = (preset.fontSizeSp * preset.lineSpacingMultiplier).sp,
                    color = preset.textColor.toColor(),
                    textAlign = if (preset.direction == com.postcraft.app.model.Direction.RTL) TextAlign.Right else TextAlign.Left,
                    fontWeight = FontWeight.Normal,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                // Check indicator
                if (isSelected) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "محدد", tint = colors.primary, size = 24.dp)
                    }
                }
            }
        }
    }
}

// Simple style similarity check
fun isStyleSimilar(style1: TemplateStyle, style2: TemplateStyle): Boolean {
    return style1.backgroundColor == style2.backgroundColor &&
           style1.textColor == style2.textColor &&
           style1.fontSizeSp == style2.fontSizeSp &&
           style1.alignment == style2.alignment &&
           style1.direction == style2.direction
}