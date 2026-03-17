package com.example.expensetrackerapp.domain.usecase.settings

import com.example.expensetrackerapp.data.repository.AppSettingsRepository
import com.example.expensetrackerapp.domain.model.ColorPalette

class SetColorPaletteUseCase(private val repo: AppSettingsRepository) {
    suspend operator fun invoke(palette: ColorPalette) = repo.setColorPalette(palette.name)
}
