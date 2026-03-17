package com.example.expensetrackerapp.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetrackerapp.core.AppContainer
import com.example.expensetrackerapp.domain.model.BudgetSummaryItem
import com.example.expensetrackerapp.domain.model.Category
import com.example.expensetrackerapp.domain.usecase.budget.DeleteBudgetUseCase
import com.example.expensetrackerapp.domain.usecase.budget.GetBudgetSummaryUseCase
import com.example.expensetrackerapp.domain.usecase.budget.SetBudgetUseCase
import com.example.expensetrackerapp.domain.usecase.category.AddCategoryUseCase
import com.example.expensetrackerapp.domain.usecase.category.DeleteCategoryUseCase
import com.example.expensetrackerapp.domain.usecase.category.GetAllCategoriesUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface BudgetUiState {
    data object Loading : BudgetUiState

    data class Ready(
        val budgetSummaryItems: List<BudgetSummaryItem>,
        val unbudgetedCategories: List<Category>,
        val totalBudget: Double,
        val defaultCurrency: String,
        val modalState: ModalState = ModalState.None
    ) : BudgetUiState {
        sealed interface ModalState {
            data object None : ModalState
            data class EditBudget(
                val categoryId: Long,
                val categoryName: String,
                val currentLimit: String = ""
            ) : ModalState
            data class AddCategory(
                val name: String = "",
                val iconKey: String = "others",
                val nameError: String? = null
            ) : ModalState
            data class DeleteCategory(val category: Category) : ModalState
        }
    }
}

class BudgetViewModel(
    private val getAllCategories: GetAllCategoriesUseCase,
    private val getBudgetSummary: GetBudgetSummaryUseCase,
    private val setBudget: SetBudgetUseCase,
    private val deleteBudget: DeleteBudgetUseCase,
    private val getSettings: GetSettingsUseCase,
    private val addCategory: AddCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<BudgetUiState>(BudgetUiState.Loading)
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getAllCategories(),
                getBudgetSummary(),
                getSettings()
            ) { categories, summaryItems, settings ->
                val budgetedIds = summaryItems.map { it.category.id }.toSet()
                val unbudgeted = categories.filter { it.id !in budgetedIds }
                val totalBudget = summaryItems.sumOf { it.monthlyLimit }
                Triple(
                    BudgetUiState.Ready(
                        budgetSummaryItems = summaryItems,
                        unbudgetedCategories = unbudgeted,
                        totalBudget = totalBudget,
                        defaultCurrency = settings.defaultCurrency
                    ),
                    Unit, Unit
                )
            }.collect { (newReady, _, _) ->
                _uiState.update { current ->
                    val currentModal = (current as? BudgetUiState.Ready)?.modalState ?: BudgetUiState.Ready.ModalState.None
                    newReady.copy(modalState = currentModal)
                }
            }
        }
    }

    fun openSetBudgetSheet(categoryId: Long, categoryName: String, currentLimit: Double?) {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(
                modalState = BudgetUiState.Ready.ModalState.EditBudget(
                    categoryId = categoryId,
                    categoryName = categoryName,
                    currentLimit = currentLimit?.toString() ?: ""
                )
            )
        }
    }

    fun closeSheet() {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(modalState = BudgetUiState.Ready.ModalState.None)
        }
    }

    fun onLimitChange(value: String) {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            val modal = ready.modalState as? BudgetUiState.Ready.ModalState.EditBudget ?: return@update current
            ready.copy(modalState = modal.copy(currentLimit = value))
        }
    }

    fun saveBudget() {
        val ready = _uiState.value as? BudgetUiState.Ready ?: return
        val modal = ready.modalState as? BudgetUiState.Ready.ModalState.EditBudget ?: return
        val limit = modal.currentLimit.toDoubleOrNull() ?: return
        viewModelScope.launch {
            setBudget(modal.categoryId, limit)
            closeSheet()
        }
    }

    fun deleteBudgetForCategory(categoryId: Long) {
        viewModelScope.launch { deleteBudget(categoryId) }
    }

    fun openAddCategorySheet() {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(modalState = BudgetUiState.Ready.ModalState.AddCategory())
        }
    }

    fun closeAddCategorySheet() {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(modalState = BudgetUiState.Ready.ModalState.None)
        }
    }

    fun onNewCategoryNameChange(value: String) {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            val modal = ready.modalState as? BudgetUiState.Ready.ModalState.AddCategory ?: return@update current
            ready.copy(modalState = modal.copy(name = value, nameError = null))
        }
    }

    fun onNewCategoryIconSelected(iconKey: String) {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            val modal = ready.modalState as? BudgetUiState.Ready.ModalState.AddCategory ?: return@update current
            ready.copy(modalState = modal.copy(iconKey = iconKey))
        }
    }

    fun saveNewCategory() {
        val ready = _uiState.value as? BudgetUiState.Ready ?: return
        val modal = ready.modalState as? BudgetUiState.Ready.ModalState.AddCategory ?: return
        if (modal.name.isBlank()) {
            _uiState.update { current ->
                val r = current as? BudgetUiState.Ready ?: return@update current
                val m = r.modalState as? BudgetUiState.Ready.ModalState.AddCategory ?: return@update current
                r.copy(modalState = m.copy(nameError = "Name is required"))
            }
            return
        }
        viewModelScope.launch {
            addCategory(modal.name.trim(), modal.iconKey)
            closeAddCategorySheet()
        }
    }

    fun requestDeleteCategory(category: Category) {
        if (category.isDefault) return
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(modalState = BudgetUiState.Ready.ModalState.DeleteCategory(category))
        }
    }

    fun cancelDeleteCategory() {
        _uiState.update { current ->
            val ready = current as? BudgetUiState.Ready ?: return@update current
            ready.copy(modalState = BudgetUiState.Ready.ModalState.None)
        }
    }

    fun confirmDeleteCategory() {
        val ready = _uiState.value as? BudgetUiState.Ready ?: return
        val modal = ready.modalState as? BudgetUiState.Ready.ModalState.DeleteCategory ?: return
        viewModelScope.launch {
            deleteCategory(modal.category)
            _uiState.update { current ->
                val r = current as? BudgetUiState.Ready ?: return@update current
                r.copy(modalState = BudgetUiState.Ready.ModalState.None)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                BudgetViewModel(
                    container.getAllCategories,
                    container.getBudgetSummary,
                    container.setBudget,
                    container.deleteBudget,
                    container.getSettings,
                    container.addCategory,
                    container.deleteCategory
                )
            }
        }
    }
}
