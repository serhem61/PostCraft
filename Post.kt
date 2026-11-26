package com.postcraft.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.postcraft.app.data.converters.TemplateStyleConverter
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val markdownContent: String = "",
    val style: TemplateStyle = TemplateStyle.defaultStyle(),
    val platform: Platform = Platform.CUSTOM,
    val customCharLimit: Int = 3000,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDraft: Boolean = true,
    val exportedImagePath: String? = null,
    val tags: String = ""
) {
    companion object {
        fun createNew(): Post = Post(
            title = "",
            content = "",
            markdownContent = "",
            style = TemplateStyle.defaultStyle(),
            platform = Platform.CUSTOM,
            customCharLimit = 3000,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isDraft = true
        )
    }

    fun copyWith(
        title: String? = null,
        content: String? = null,
        markdownContent: String? = null,
        style: TemplateStyle? = null,
        platform: Platform? = null,
        customCharLimit: Int? = null,
        updatedAt: Long? = null,
        isDraft: Boolean? = null,
        exportedImagePath: String? = null,
        tags: String? = null
    ): Post = copy(
        title = title ?: this.title,
        content = content ?: this.content,
        markdownContent = markdownContent ?: this.markdownContent,
        style = style ?: this.style,
        platform = platform ?: this.platform,
        customCharLimit = customCharLimit ?: this.customCharLimit,
        updatedAt = updatedAt ?: System.currentTimeMillis(),
        isDraft = isDraft ?: this.isDraft,
        exportedImagePath = exportedImagePath ?: this.exportedImagePath,
        tags = tags ?: this.tags
    )

    val charCount: Int
        get() = content.length

    val wordCount: Int
        get() = content.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }.size

    val effectiveCharLimit: Int
        get() = if (platform == Platform.CUSTOM) customCharLimit else platform.charLimit

    val isOverLimit: Boolean
        get() = charCount > effectiveCharLimit

    val progressPercent: Float
        get() = if (effectiveCharLimit > 0) (charCount.toFloat() / effectiveCharLimit * 100).coerceIn(0f, 100f) else 0f
}

@Serializable
enum class Platform(val charLimit: Int, val displayName: String) {
    TWITTER(280, "تويتر/إكس"),
    THREADS(500, "ثريدز"),
    LINKEDIN(3000, "لينكدإن"),
    INSTAGRAM(2200, "انستجرام"),
    FACEBOOK(63206, "فيسبوك"),
    BLUESKY(300, "بلوسكاي"),
    MASTODON(500, "ماستودون"),
    CUSTOM(3000, "مخصص")
}

@Serializable
@TypeConverters(TemplateStyleConverter::class)
data class TemplateStyle(
    val backgroundColor: Int = 0xFF0B0F17,
    val textColor: Int = 0xFFE6EDF7,
    val fontFamily: String = "sans-serif",
    val fontSizeSp: Float = 18f,
    val lineSpacingMultiplier: Float = 1.6f,
    val paddingDp: Float = 24f,
    val alignment: Alignment = Alignment.START,
    val direction: Direction = Direction.RTL,
    val showWatermark: Boolean = false,
    val watermarkText: String = "PostCraft",
    val backgroundImagePath: String? = null,
    val backgroundType: BackgroundType = BackgroundType.SOLID,
    val gradientStart: Int? = null,
    val gradientEnd: Int? = null,
    val gradientAngle: Float = 135f
) {
    companion object {
        fun defaultStyle(): TemplateStyle = TemplateStyle()

        val presets: List<TemplateStyle> = listOf(
            // Dark Modern
            TemplateStyle(
                backgroundColor = 0xFF0B0F17,
                textColor = 0xFFE6EDF7,
                fontSizeSp = 20f,
                lineSpacingMultiplier = 1.7f,
                paddingDp = 32f,
                alignment = Alignment.CENTER
            ),
            // Purple Dream
            TemplateStyle(
                backgroundColor = 0xFF1A0F2E,
                textColor = 0xFFF0E6FF,
                fontSizeSp = 20f,
                lineSpacingMultiplier = 1.7f,
                paddingDp = 32f,
                alignment = Alignment.CENTER,
                backgroundType = BackgroundType.GRADIENT,
                gradientStart = 0xFF1A0F2E,
                gradientEnd = 0xFF2D1B4E,
                gradientAngle = 135f
            ),
            // Ocean Breeze
            TemplateStyle(
                backgroundColor = 0xFF0F1A2E,
                textColor = 0xFFE6F7FF,
                fontSizeSp = 19f,
                lineSpacingMultiplier = 1.6f,
                paddingDp = 28f,
                alignment = Alignment.START,
                backgroundType = BackgroundType.GRADIENT,
                gradientStart = 0xFF0F1A2E,
                gradientEnd = 0xFF1A3A5C,
                gradientAngle = 120f
            ),
            // Clean Minimal
            TemplateStyle(
                backgroundColor = 0xFFFFFFFF,
                textColor = 0xFF1E293B,
                fontSizeSp = 18f,
                lineSpacingMultiplier = 1.6f,
                paddingDp = 24f,
                alignment = Alignment.START
            ),
            // Nature Green
            TemplateStyle(
                backgroundColor = 0xFF0D1B1B,
                textColor = 0xFFE6FFE6,
                fontSizeSp = 19f,
                lineSpacingMultiplier = 1.6f,
                paddingDp = 28f,
                alignment = Alignment.CENTER,
                backgroundType = BackgroundType.GRADIENT,
                gradientStart = 0xFF0D1B1B,
                gradientEnd = 0xFF1A3D3D,
                gradientAngle = 135f
            ),
            // Warm Sunset
            TemplateStyle(
                backgroundColor = 0xFF2E1A0F,
                textColor = 0xFFFFF0E6,
                fontSizeSp = 20f,
                lineSpacingMultiplier = 1.7f,
                paddingDp = 32f,
                alignment = Alignment.CENTER,
                backgroundType = BackgroundType.GRADIENT,
                gradientStart = 0xFF2E1A0F,
                gradientEnd = 0xFF4A2C1A,
                gradientAngle = 45f
            ),
            // Midnight Dark
            TemplateStyle(
                backgroundColor = 0xFF1E1E1E,
                textColor = 0xFFF5F5F5,
                fontSizeSp = 19f,
                lineSpacingMultiplier = 1.6f,
                paddingDp = 28f,
                alignment = Alignment.START
            ),
            // Blue Professional
            TemplateStyle(
                backgroundColor = 0xFF0F1C2E,
                textColor = 0xFFE6F0FF,
                fontSizeSp = 18f,
                lineSpacingMultiplier = 1.5f,
                paddingDp = 24f,
                alignment = Alignment.START,
                backgroundType = BackgroundType.GRADIENT,
                gradientStart = 0xFF0F1C2E,
                gradientEnd = 0xFF1A3A5E,
                gradientAngle = 135f
            )
        )
    }
}

@Serializable
enum class Alignment {
    START, CENTER, END
}

@Serializable
enum class Direction {
    RTL, LTR
}

@Serializable
enum class BackgroundType {
    SOLID, GRADIENT, IMAGE
}