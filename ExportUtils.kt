package com.postcraft.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.postcraft.app.model.Alignment
import com.postcraft.app.model.BackgroundType
import com.postcraft.app.model.Direction
import com.postcraft.app.model.Post
import com.postcraft.app.model.TemplateStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    // Export as text file
    @Suppress("UNUSED_PARAMETER")
    suspend fun exportAsText(
        context: Context,
        post: Post,
        format: String = "txt"
    ): Uri? = withContext(Dispatchers.IO) {
        val content = when (format) {
            "md" -> buildMarkdownContent(post)
            "json" -> buildJsonContent(post)
            else -> buildPlainTextContent(post)
        }

        val fileName = generateFileName(post, format)
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, when (format) {
                "md" -> "text/markdown"
                "json" -> "application/json"
                else -> "text/plain"
            })
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/PostCraft")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            ?: return@withContext null

        resolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(content.toByteArray())
        } ?: return@withContext null

        uri
    }

    // Export as image
    @Suppress("UNUSED_PARAMETER")
    suspend fun exportAsImage(
        context: Context,
        post: Post,
        quality: String = "high"
    ): Uri? = withContext(Dispatchers.IO) {
        val bitmap = createPostBitmap(post, quality)
        val fileName = generateFileName(post, "png")
        val mimeType = "image/png"

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PostCraft")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return@withContext null

        resolver.openOutputStream(uri)?.use { outputStream ->
            val compressQuality = when (quality) {
                "high" -> 100
                "medium" -> 90
                else -> 70
            }
            bitmap.compress(Bitmap.CompressFormat.PNG, compressQuality, outputStream)
        } ?: return@withContext null

        bitmap.recycle()
        uri
    }

    private fun createPostBitmap(post: Post, quality: String): Bitmap {
        val style = post.style
        val width = 1080
        val height = calculatePostHeight(post, width)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw background
        drawBackground(canvas, style, width, height)

        // Draw text
        drawText(canvas, post, style, width, height)

        // Draw watermark if enabled
        if (style.showWatermark && style.watermarkText.isNotBlank()) {
            drawWatermark(canvas, style, width, height)
        }

        return bitmap
    }

    private fun calculatePostHeight(post: Post, width: Int): Int {
        val style = post.style
        val padding = (style.paddingDp * 4).toInt() // approximate
        val fontSizePx = (style.fontSizeSp * 4).toInt() // approximate
        val lineHeight = (fontSizePx * style.lineSpacingMultiplier).toInt()

        val lines = post.content.lines().size
        val textHeight = lines * lineHeight

        return (padding + textHeight + 200).coerceIn(1080, 4000) // min 1080, max 4000
    }

    private fun drawBackground(canvas: Canvas, style: TemplateStyle, width: Int, height: Int) {
        when (style.backgroundType) {
            BackgroundType.SOLID -> {
                canvas.drawColor(style.backgroundColor)
            }
            BackgroundType.GRADIENT -> {
                val gradientStart = style.gradientStart ?: style.backgroundColor
                val gradientEnd = style.gradientEnd ?: style.backgroundColor
                val shader = android.graphics.LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    gradientStart, gradientEnd,
                    android.graphics.Shader.TileMode.CLAMP
                )
                val paint = Paint().apply { this.shader = shader }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }
            BackgroundType.IMAGE -> {
                // TODO: Load and draw background image
                canvas.drawColor(style.backgroundColor)
            }
        }
    }

    private fun drawText(canvas: Canvas, post: Post, style: TemplateStyle, width: Int, height: Int) {
        val paint = Paint().apply {
            color = style.textColor
            textSize = style.fontSizeSp * 4 // convert sp to px approximately
            isAntiAlias = true
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textAlign = when (style.alignment) {
                Alignment.CENTER -> Paint.Align.CENTER
                Alignment.END -> Paint.Align.RIGHT
                else -> Paint.Align.LEFT
            }
        }

        val padding = (style.paddingDp * 4).toInt()
        val lineHeight = (paint.textSize * style.lineSpacingMultiplier).toInt()
        val maxWidth = width - 2 * padding

        // Handle RTL
        val textDirection = if (style.direction == Direction.RTL) android.text.TextDirection.RTL else android.text.TextDirection.LTR

        val lines = post.content.lines().toList()
        var y = padding + paint.textSize.toInt()

        for (line in lines) {
            if (y > height - padding) break

            // Simple word wrapping
            val words = line.split(" ")
            var currentLine = ""

            for (word in words) {
                val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                val bounds = android.graphics.Rect()
                paint.getTextBounds(testLine, 0, testLine.length, bounds)

                if (bounds.width() > maxWidth) {
                    // Draw current line
                    drawLine(canvas, currentLine, paint, padding, y, width, style)
                    y += lineHeight
                    currentLine = word
                } else {
                    currentLine = testLine
                }
            }

            if (currentLine.isNotBlank()) {
                drawLine(canvas, currentLine, paint, padding, y, width, style)
                y += lineHeight
            }
        }
    }

    private fun drawLine(
        canvas: Canvas,
        text: String,
        paint: Paint,
        padding: Int,
        y: Int,
        width: Int,
        style: TemplateStyle
    ) {
        val x = when (style.alignment) {
            Alignment.CENTER -> width / 2f
            Alignment.END -> width - padding
            else -> padding.toFloat()
        }

        if (style.direction == Direction.RTL) {
            canvas.drawText(text, x, y.toFloat(), paint)
        } else {
            canvas.drawText(text, x, y.toFloat(), paint)
        }
    }

    private fun drawWatermark(canvas: Canvas, style: TemplateStyle, width: Int, height: Int) {
        val paint = Paint().apply {
            color = style.textColor
            textSize = 24f
            isAntiAlias = true
            alpha = 80 // semi-transparent
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(
            style.watermarkText,
            width / 2f,
            (height - 40).toFloat(),
            paint
        )
    }

    private fun generateFileName(post: Post, extension: String): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val title = post.title.ifBlank { "post" }
            .replace(Regex("[^\\w\\u0600-\\u06FF\\s-]"), "")
            .replace(" ", "_")
            .take(50)
        return "${title}_${timestamp}.$extension"
    }

    private fun buildPlainTextContent(post: Post): String {
        return buildString {
            appendLine(post.title.ifBlank { "منشور بدون عنوان" })
            appendLine("".padEnd(50, '='))
            appendLine("")
            appendLine(post.content)
            appendLine("")
            appendLine("".padEnd(50, '-'))
            appendLine("منشور تم في: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(java.util.Date(post.createdAt))}")
            appendLine("المنصة: ${post.platform.displayName}")
            if (post.platform == com.postcraft.app.model.Platform.CUSTOM) {
                appendLine("الحد المخصص: ${post.customCharLimit} حرف")
            }
            appendLine("عدد الأحرف: ${post.charCount}")
            appendLine("عدد الكلمات: ${post.wordCount}")
        }
    }

    private fun buildMarkdownContent(post: Post): String {
        return buildString {
            appendLine("# ${post.title.ifBlank { "منشور بدون عنوان" }}")
            appendLine("")
            appendLine(post.content)
            appendLine("")
            appendLine("---")
            appendLine("*المنصة: ${post.platform.displayName}*")
            if (post.platform == com.postcraft.app.model.Platform.CUSTOM) {
                appendLine("*الحد المخصص: ${post.customCharLimit} حرف*")
            }
            appendLine("*عدد الأحرف: ${post.charCount}*")
            appendLine("*عدد الكلمات: ${post.wordCount}*")
            appendLine("*تاريخ الإنشاء: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(java.util.Date(post.createdAt))}*")
        }
    }

    private fun buildJsonContent(post: Post): String {
        return kotlinx.serialization.json.Json { prettyPrint = true }.encodeToString(com.postcraft.app.model.Post.serializer(), post)
    }
}

inline fun String.ifBlank(block: () -> String): String = if (isBlank()) block() else this