package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "panchatantra_reader_prefs"
)

class ReaderPreferences(private val context: Context) {

    private object Keys {
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val LINE_HEIGHT = floatPreferencesKey("line_height_multiplier")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val KEEP_AWAKE = booleanPreferencesKey("keep_screen_awake")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ReaderThemeMode.PAPER.name
        val styleName = prefs[Keys.FONT_STYLE] ?: ReaderFontStyle.SERIF.name
        ReaderSettings(
            fontSizeSp = (prefs[Keys.FONT_SIZE] ?: 18f).coerceIn(14f, 28f),
            lineHeightMultiplier = (prefs[Keys.LINE_HEIGHT] ?: 1.72f).coerceIn(1.4f, 2.2f),
            themeMode = runCatching { ReaderThemeMode.valueOf(themeName) }
                .getOrDefault(ReaderThemeMode.PAPER),
            fontStyle = runCatching { ReaderFontStyle.valueOf(styleName) }
                .getOrDefault(ReaderFontStyle.SERIF),
            keepScreenAwake = prefs[Keys.KEEP_AWAKE] ?: true
        )
    }

    suspend fun updateFontSize(sizeSp: Float) {
        context.readerDataStore.edit { it[Keys.FONT_SIZE] = sizeSp.coerceIn(14f, 28f) }
    }

    suspend fun updateLineHeight(multiplier: Float) {
        context.readerDataStore.edit { it[Keys.LINE_HEIGHT] = multiplier.coerceIn(1.4f, 2.2f) }
    }

    suspend fun updateThemeMode(mode: ReaderThemeMode) {
        context.readerDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateFontStyle(style: ReaderFontStyle) {
        context.readerDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun updateKeepScreenAwake(awake: Boolean) {
        context.readerDataStore.edit { it[Keys.KEEP_AWAKE] = awake }
    }
}
