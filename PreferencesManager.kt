package com.postcraft.app.util

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.rx3.RxDataStore
import androidx.datastore.preferences.rx3.preferencesDataStore
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.schedulers.Schedulers

// Simple SharedPreferences wrapper for now (can upgrade to DataStore later)
class PreferencesManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("postcraft_prefs", Context.MODE_PRIVATE)

    // Theme
    var themeMode: Int
        get() = prefs.getInt("theme_mode", 0) // 0=system, 1=light, 2=dark
        set(value) = prefs.edit().putInt("theme_mode", value).apply()

    // Language
    var language: String
        get() = prefs.getString("language", "ar") ?: "ar"
        set(value) = prefs.edit().putString("language", value).apply()

    // Editor settings
    var autoSaveDrafts: Boolean
        get() = prefs.getBoolean("auto_save_drafts", true)
        set(value) = prefs.edit().putBoolean("auto_save_drafts", value).apply()

    var showCharCount: Boolean
        get() = prefs.getBoolean("show_char_count", true)
        set(value) = prefs.edit().putBoolean("show_char_count", value).apply()

    var showWordCount: Boolean
        get() = prefs.getBoolean("show_word_count", true)
        set(value) = prefs.edit().putBoolean("show_word_count", value).apply()

    var defaultPlatform: String
        get() = prefs.getString("default_platform", "CUSTOM") ?: "CUSTOM"
        set(value) = prefs.edit().putString("default_platform", value).apply()

    var defaultCharLimit: Int
        get() = prefs.getInt("default_char_limit", 3000)
        set(value) = prefs.edit().putInt("default_char_limit", value).apply()

    // Export settings
    var exportQuality: String
        get() = prefs.getString("export_quality", "high") ?: "high"
        set(value) = prefs.edit().putString("export_quality", value).apply()

    var exportFormat: String
        get() = prefs.getString("export_format", "png") ?: "png"
        set(value) = prefs.edit().putString("export_format", value).apply()

    // Last used template
    var lastTemplateIndex: Int
        get() = prefs.getInt("last_template_index", 0)
        set(value) = prefs.edit().putInt("last_template_index", value).apply()

    fun resetToDefaults() {
        prefs.edit().clear().apply()
    }
}