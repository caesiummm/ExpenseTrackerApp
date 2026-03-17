package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.datastore.AppSettingsDataStore
import com.example.expensetrackerapp.domain.model.AppSettings
import com.example.expensetrackerapp.domain.model.ColorPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal class AppSettingsRepositoryImpl(private val dataStore: AppSettingsDataStore) : AppSettingsRepository {
    override fun observeSettings(): Flow<AppSettings> = combine(
        dataStore.defaultCurrency,
        dataStore.colorPalette
    ) { currency, palette ->
        AppSettings(
            defaultCurrency = currency,
            colorPalette = try { ColorPalette.valueOf(palette) } catch (e: Exception) { ColorPalette.SLATE }
        )
    }

    override suspend fun setDefaultCurrency(currency: String) = dataStore.setDefaultCurrency(currency)
    override suspend fun setColorPalette(palette: String) = dataStore.setColorPalette(palette)
}
