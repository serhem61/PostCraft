package com.postcraft.app.data.converters

import androidx.room.TypeConverter
import com.postcraft.app.model.TemplateStyle
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TemplateStyleConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun toJson(style: TemplateStyle?): String? {
        return style?.let { json.encodeToString(TemplateStyle.serializer(), it) }
    }

    @TypeConverter
    fun fromJson(jsonString: String?): TemplateStyle? {
        return jsonString?.let { json.decodeFromString(TemplateStyle.serializer(), it) }
    }
}