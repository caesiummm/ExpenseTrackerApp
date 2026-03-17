package com.example.expensetrackerapp.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class AppSettingsDataStore(private val context: Context) {

    companion object {
        val KEY_DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
        val KEY_COLOR_PALETTE = stringPreferencesKey("color_palette")
    }

    val defaultCurrency: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[KEY_DEFAULT_CURRENCY] ?: "MYR" }

    val colorPalette: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[KEY_COLOR_PALETTE] ?: "SLATE" }

    suspend fun setDefaultCurrency(currency: String) {
        context.dataStore.edit { prefs -> prefs[KEY_DEFAULT_CURRENCY] = currency }
    }

    suspend fun setColorPalette(palette: String) {
        context.dataStore.edit { prefs -> prefs[KEY_COLOR_PALETTE] = palette }
    }
}
