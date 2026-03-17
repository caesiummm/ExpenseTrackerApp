package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setDefaultCurrency(currency: String)
    suspend fun setColorPalette(palette: String)
}
