package com.example.expensetrackerapp.domain.usecase.settings

import com.example.expensetrackerapp.data.repository.AppSettingsRepository
import com.example.expensetrackerapp.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

class GetSettingsUseCase(private val repo: AppSettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repo.observeSettings()
}
