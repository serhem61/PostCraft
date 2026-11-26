package com.postcraft.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.ArrowBack
import androidx.compose.material3.icons.filled.Brightness4
import androidx.compose.material3.icons.filled.ColorLens
import androidx.compose.material3.icons.filled.DeleteForever
import androidx.compose.material3.icons.filled.Language
import androidx.compose.material3.icons.filled.FormatListNumbered
import androidx.compose.material3.icons.filled.Save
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
import com.postcraft.app.ui.components.PostCraftAppBar
import com.postcraft.app.ui.theme.PostCraftTheme
import com.postcraft.app.util.PreferencesManager

@Composable
fun SettingsScreen(
    preferences: PreferencesManager,
    onClose: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme

    var themeMode by remember { mutableStateOf(preferences.themeMode) }
    var language by remember { mutableStateOf(preferences.language) }
    var autoSave by remember { mutableStateOf(preferences.autoSaveDrafts) }
    var showCharCount by remember { mutableStateOf(preferences.showCharCount) }
    var showWordCount by remember { mutableStateOf(preferences.showWordCount) }
    var exportQuality by remember { mutableStateOf(preferences.exportQuality) }
    var exportFormat by remember { mutableStateOf(preferences.exportFormat) }

    Column(
        modifier = modifier.fillMaxSize().background(colors.background),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // App Bar
        PostCraftAppBar(
            title = "الإعدادات",
            showBack = true,
            onBack = {
                // Save preferences
                preferences.themeMode = themeMode
                preferences.language = language
                preferences.autoSaveDrafts = autoSave
                preferences.showCharCount = showCharCount
                preferences.showWordCount = showWordCount
                preferences.exportQuality = exportQuality
                preferences.exportFormat = exportFormat
                onClose()
            }
        )

        Divider(color = colors.outlineVariant, thickness = 0.5.dp)

        // Settings list
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Appearance section
            SettingsSection(title = "المظهر") {
                SettingRow(
                    title = "الوضع",
                    subtitle = "اختر مظهر التطبيق",
                    icon = Icons.Default.Brightness4,
                    trailing = {
                        androidx.compose.material3.SegmentedButton(
                            selected = { themeMode },
                            onClick = { themeMode = it },
                            singleChoice = true
                        ) {
                            listOf("النظام", "فاتح", "داكن").forEachIndexed { index, label ->
                                androidx.compose.material3.Segment(
                                    label = { Text(label, style = androidx.compose.material3.Typography.labelSmall) },
                                    selected = index == themeMode,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                )
            }

            // Language section
            SettingsSection(title = "اللغة") {
                SettingRow(
                    title = "لغة الواجهة",
                    subtitle = "اختر لغة التطبيق",
                    icon = Icons.Default.Language,
                    trailing = {
                        androidx.compose.material3.SegmentedButton(
                            selected = { if (language == "ar") 0 else 1 },
                            onClick = { language = if (it == 0) "ar" else "en" },
                            singleChoice = true
                        ) {
                            listOf("العربية", "English").forEachIndexed { index, label ->
                                androidx.compose.material3.Segment(
                                    label = { Text(label, style = androidx.compose.material3.Typography.labelSmall) },
                                    selected = (index == 0 && language == "ar") || (index == 1 && language == "en"),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                )
            }

            // Editor section
            SettingsSection(title = "المحرر") {
                SettingRow(
                    title = "الحفظ التلقائي للمسودات",
                    subtitle = "حفظ التغييرات تلقائياً أثناء الكتابة",
                    icon = Icons.Default.Save,
                    trailing = {
                        Switch(
                            checked = autoSave,
                            onCheckedChange = { autoSave = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                thumbColor = androidx.compose.material3.SwitchDefaults.thumbColor(checkedColor = colors.primary),
                                trackColor = androidx.compose.material3.SwitchDefaults.trackColor(checkedColor = colors.primaryContainer)
                            )
                        )
                    }
                )
                SettingRow(
                    title = "إظهار عداد الأحرف",
                    subtitle = "عرض عدد الأحرف أثناء الكتابة",
                    icon = Icons.Default.TextFields,
                    trailing = {
                        Switch(
                            checked = showCharCount,
                            onCheckedChange = { showCharCount = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                thumbColor = androidx.compose.material3.SwitchDefaults.thumbColor(checkedColor = colors.primary),
                                trackColor = androidx.compose.material3.SwitchDefaults.trackColor(checkedColor = colors.primaryContainer)
                            )
                        )
                    }
                )
                SettingRow(
                    title = "إظهار عداد الكلمات",
                    subtitle = "عرض عدد الكلمات أثناء الكتابة",
                    icon = Icons.Default.FormatListNumbered,
                    trailing = {
                        Switch(
                            checked = showWordCount,
                            onCheckedChange = { showWordCount = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                thumbColor = androidx.compose.material3.SwitchDefaults.thumbColor(checkedColor = colors.primary),
                                trackColor = androidx.compose.material3.SwitchDefaults.trackColor(checkedColor = colors.primaryContainer)
                            )
                        )
                    }
                )
            }

            // Export section
            SettingsSection(title = "التصدير") {
                SettingRow(
                    title = "جودة الصورة",
                    subtitle = "جودة الصورة المصدرة",
                    icon = Icons.Default.ColorLens,
                    trailing = {
                        androidx.compose.material3.MenuAnchor { anchor ->
                            androidx.compose.material3.FilledButton(
                                onClick = { anchor.open() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                                    containerColor = colors.surfaceContainer,
                                    contentColor = colors.onSurface
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(when (exportQuality) {
                                        "high" -> "عالية (PNG)"
                                        "medium" -> "متوسطة (JPEG 90%)"
                                        else -> "منخفضة (JPEG 70%)"
                                    }, style = androidx.compose.material3.Typography.labelMedium)
                                    Icon(Icons.Default.ExpandMore, contentDescription = null, tint = colors.onSurfaceVariant)
                                }
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = anchor.isOpen,
                                onDismissRequest = { anchor.close() }
                            ) {
                                listOf("high" to "عالية (PNG)", "medium" to "متوسطة (JPEG 90%)", "low" to "منخفضة (JPEG 70%)").forEach { (value, label) ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(label, style = androidx.compose.material3.Typography.bodyMedium) },
                                        onClick = { exportQuality = value; anchor.close() },
                                        leadingIcon = {
                                            if (exportQuality == value) {
                                                Icon(Icons.Default.Check, tint = colors.primary)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
                SettingRow(
                    title = "تنسيق التصدير",
                    subtitle = "تنسيق الملف للتصدير النصي",
                    icon = Icons.Default.Description,
                    trailing = {
                        androidx.compose.material3.MenuAnchor { anchor ->
                            androidx.compose.material3.FilledButton(
                                onClick = { anchor.open() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = androidx.compose.material3.ButtonDefaults.filledButtonColors(
                                    containerColor = colors.surfaceContainer,
                                    contentColor = colors.onSurface
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(when (exportFormat) {
                                        "txt" -> "نص عادي (.txt)"
                                        "md" -> "Markdown (.md)"
                                        else -> "JSON (.json)"
                                    }, style = androidx.compose.material3.Typography.labelMedium)
                                    Icon(Icons.Default.ExpandMore, contentDescription = null, tint = colors.onSurfaceVariant)
                                }
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = anchor.isOpen,
                                onDismissRequest = { anchor.close() }
                            ) {
                                listOf("txt" to "نص عادي (.txt)", "md" to "Markdown (.md)", "json" to "JSON (.json)").forEach { (value, label) ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(label, style = androidx.compose.material3.Typography.bodyMedium) },
                                        onClick = { exportFormat = value; anchor.close() },
                                        leadingIcon = {
                                            if (exportFormat == value) {
                                                Icon(Icons.Default.Check, tint = colors.primary)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            }

            // Data section
            SettingsSection(title = "البيانات") {
                SettingRow(
                    title = "مسح جميع البيانات",
                    subtitle = "حذف جميع المنشورات والإعدادات (لا يمكن التراجع)",
                    icon = Icons.Default.DeleteForever,
                    titleColor = colors.error,
                    trailing = {
                        androidx.compose.material3.TextButton(onClick = { /* TODO: show confirmation dialog */ }) {
                            Text("مسح", color = colors.error, fontWeight = FontWeight.Medium)
                        }
                    }
                )
            }

            // About section
            SettingsSection(title = "حول") {
                SettingRow(
                    title = "PostCraft",
                    subtitle = "الإصدار 1.0.0\nتطبيق تصميم منشورات نصية بسيطة",
                    icon = Icons.Default.Info,
                    trailing = {}
                )
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = androidx.compose.material3.Typography.titleSmall,
            color = colors.primary,
            fontWeight = FontWeight.Medium
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = colors.surfaceContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleColor: Color = PostCraftTheme.colorScheme.onSurface,
    trailing: @Composable () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.primary, size = 24.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = androidx.compose.material3.Typography.bodyMedium, color = titleColor, fontWeight = FontWeight.Medium)
                Text(text = subtitle, style = androidx.compose.material3.Typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        trailing()
    }
}