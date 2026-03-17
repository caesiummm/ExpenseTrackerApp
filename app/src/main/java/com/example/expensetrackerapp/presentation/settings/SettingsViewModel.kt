package com.example.expensetrackerapp.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetrackerapp.core.AppContainer
import com.example.expensetrackerapp.domain.model.ColorPalette
import com.example.expensetrackerapp.domain.model.ExportFormat
import com.example.expensetrackerapp.domain.usecase.settings.ExportDataUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import com.example.expensetrackerapp.domain.usecase.settings.SetColorPaletteUseCase
import com.example.expensetrackerapp.domain.usecase.settings.SetCurrencyUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class ExportState {
    object Idle : ExportState()
    object InProgress : ExportState()
    data class Success(val filePath: String) : ExportState()
    data class Error(val message: String) : ExportState()
}

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data class Ready(
        val defaultCurrency: String,
        val colorPalette: ColorPalette,
        val currencyInput: String,
        val exportState: ExportState = ExportState.Idle
    ) : SettingsUiState
}

class SettingsViewModel(
    private val getSettings: GetSettingsUseCase,
    private val setCurrency: SetCurrencyUseCase,
    private val setColorPalette: SetColorPaletteUseCase,
    private val exportData: ExportDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getSettings().collect { settings ->
                _uiState.update { current ->
                    when (current) {
                        SettingsUiState.Loading -> SettingsUiState.Ready(
                            defaultCurrency = settings.defaultCurrency,
                            colorPalette = settings.colorPalette,
                            currencyInput = settings.defaultCurrency
                        )
                        is SettingsUiState.Ready -> current.copy(
                            defaultCurrency = settings.defaultCurrency,
                            colorPalette = settings.colorPalette
                        )
                    }
                }
            }
        }
    }

    fun onCurrencyInputChange(value: String) {
        _uiState.update { current ->
            val ready = current as? SettingsUiState.Ready ?: return@update current
            ready.copy(currencyInput = value.uppercase().take(3))
        }
    }

    fun saveCurrency() {
        val ready = _uiState.value as? SettingsUiState.Ready ?: return
        val input = ready.currencyInput.trim()
        if (input.length == 3) {
            viewModelScope.launch { setCurrency(input) }
        }
    }

    fun setColorPalette(palette: ColorPalette) {
        viewModelScope.launch { setColorPalette.invoke(palette) }
    }

    fun export(context: Context, format: ExportFormat) {
        _uiState.update { current ->
            val ready = current as? SettingsUiState.Ready ?: return@update current
            ready.copy(exportState = ExportState.InProgress)
        }
        viewModelScope.launch {
            try {
                val file = exportData(context, format)
                _uiState.update { current ->
                    val ready = current as? SettingsUiState.Ready ?: return@update current
                    ready.copy(exportState = ExportState.Success(file.absolutePath))
                }
            } catch (e: Exception) {
                _uiState.update { current ->
                    val ready = current as? SettingsUiState.Ready ?: return@update current
                    ready.copy(exportState = ExportState.Error(e.message ?: "Export failed"))
                }
            }
        }
    }

    fun clearExportState() {
        _uiState.update { current ->
            val ready = current as? SettingsUiState.Ready ?: return@update current
            ready.copy(exportState = ExportState.Idle)
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                SettingsViewModel(
                    container.getSettings,
                    container.setCurrency,
                    container.setColorPalette,
                    container.exportData
                )
            }
        }
    }
}
