package com.example.expensetrackerapp.presentation.fixedcost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetrackerapp.core.AppContainer
import com.example.expensetrackerapp.domain.model.Category
import com.example.expensetrackerapp.domain.model.FixedCost
import com.example.expensetrackerapp.domain.usecase.category.GetAllCategoriesUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.AddFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.DeleteFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.GetAllFixedCostsUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.ToggleFixedCostActiveUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.UpdateFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FixedCostUiState {
    data object Loading : FixedCostUiState

    data class Ready(
        val fixedCosts: List<FixedCost>,
        val categories: List<Category>,
        val defaultCurrency: String,
        val sheetState: SheetState = SheetState.Closed,
        val pendingDeleteFixedCost: FixedCost? = null
    ) : FixedCostUiState {
        sealed interface SheetState {
            data object Closed : SheetState
            data object AddNew : SheetState
            data class Editing(val fixedCost: FixedCost) : SheetState
        }
    }
}

class FixedCostViewModel(
    private val getAllFixedCosts: GetAllFixedCostsUseCase,
    private val getAllCategories: GetAllCategoriesUseCase,
    private val addFixedCost: AddFixedCostUseCase,
    private val updateFixedCost: UpdateFixedCostUseCase,
    private val deleteFixedCost: DeleteFixedCostUseCase,
    private val toggleFixedCostActive: ToggleFixedCostActiveUseCase,
    private val getSettings: GetSettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<FixedCostUiState>(FixedCostUiState.Loading)
    val uiState: StateFlow<FixedCostUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getAllFixedCosts(),
                getAllCategories(),
                getSettings()
            ) { fixedCosts, categories, settings ->
                Triple(fixedCosts, categories, settings)
            }.collect { (fixedCosts, categories, settings) ->
                val currentReady = _uiState.value as? FixedCostUiState.Ready
                _uiState.value = FixedCostUiState.Ready(
                    fixedCosts = fixedCosts,
                    categories = categories,
                    defaultCurrency = settings.defaultCurrency,
                    sheetState = currentReady?.sheetState ?: FixedCostUiState.Ready.SheetState.Closed,
                    pendingDeleteFixedCost = currentReady?.pendingDeleteFixedCost
                )
            }
        }
    }

    fun openAddSheet() {
        _uiState.update { current ->
            val ready = current as? FixedCostUiState.Ready ?: return@update current
            ready.copy(sheetState = FixedCostUiState.Ready.SheetState.AddNew)
        }
    }

    fun openEditSheet(fixedCost: FixedCost) {
        _uiState.update { current ->
            val ready = current as? FixedCostUiState.Ready ?: return@update current
            ready.copy(sheetState = FixedCostUiState.Ready.SheetState.Editing(fixedCost))
        }
    }

    fun closeSheet() {
        _uiState.update { current ->
            val ready = current as? FixedCostUiState.Ready ?: return@update current
            ready.copy(sheetState = FixedCostUiState.Ready.SheetState.Closed)
        }
    }

    fun saveFixedCost(name: String, amount: Double, categoryId: Long?) {
        val ready = _uiState.value as? FixedCostUiState.Ready ?: return
        viewModelScope.launch {
            when (val sheet = ready.sheetState) {
                is FixedCostUiState.Ready.SheetState.Editing ->
                    updateFixedCost(sheet.fixedCost.copy(name = name, amount = amount, categoryId = categoryId))
                FixedCostUiState.Ready.SheetState.AddNew ->
                    addFixedCost(name, amount, categoryId)
                FixedCostUiState.Ready.SheetState.Closed -> return@launch
            }
            closeSheet()
        }
    }

    fun toggleActive(id: Long, isActive: Boolean) {
        viewModelScope.launch { toggleFixedCostActive(id, isActive) }
    }

    fun requestDelete(fixedCost: FixedCost) {
        _uiState.update { current ->
            val ready = current as? FixedCostUiState.Ready ?: return@update current
            ready.copy(pendingDeleteFixedCost = fixedCost)
        }
    }

    fun cancelDelete() {
        _uiState.update { current ->
            val ready = current as? FixedCostUiState.Ready ?: return@update current
            ready.copy(pendingDeleteFixedCost = null)
        }
    }

    fun confirmDelete() {
        val ready = _uiState.value as? FixedCostUiState.Ready ?: return
        val toDelete = ready.pendingDeleteFixedCost ?: return
        viewModelScope.launch {
            deleteFixedCost(toDelete)
            _uiState.update { current ->
                val r = current as? FixedCostUiState.Ready ?: return@update current
                r.copy(pendingDeleteFixedCost = null)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                FixedCostViewModel(
                    container.getAllFixedCosts,
                    container.getAllCategories,
                    container.addFixedCost,
                    container.updateFixedCost,
                    container.deleteFixedCost,
                    container.toggleFixedCostActive,
                    container.getSettings
                )
            }
        }
    }
}
