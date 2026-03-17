package com.example.expensetrackerapp.domain.usecase.settings

import com.example.expensetrackerapp.data.repository.AppSettingsRepository

class SetCurrencyUseCase(private val repo: AppSettingsRepository) {
    suspend operator fun invoke(currency: String) = repo.setDefaultCurrency(currency)
}
