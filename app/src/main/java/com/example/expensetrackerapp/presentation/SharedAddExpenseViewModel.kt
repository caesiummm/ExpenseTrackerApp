package com.example.expensetrackerapp.presentation

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.core.AppContainer
import com.example.expensetrackerapp.core.util.Constants
import com.example.expensetrackerapp.domain.model.Category
import com.example.expensetrackerapp.domain.model.Event
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import com.example.expensetrackerapp.domain.usecase.category.GetAllCategoriesUseCase
import com.example.expensetrackerapp.domain.usecase.event.AddEventUseCase
import com.example.expensetrackerapp.domain.usecase.event.GetAllEventsUseCase
import com.example.expensetrackerapp.domain.usecase.expense.AddExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.expense.UpdateExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AddExpenseUiState(
    val isSheetOpen: Boolean = false,
    val categories: List<Category> = emptyList(),
    val events: List<Event> = emptyList(),
    val defaultCurrency: String = Constants.DEFAULT_CURRENCY,
    val amount: String = "",
    val description: String = "",
    val selectedCategoryId: Long? = null,
    @StringRes val amountError: Int? = null,
    val isSaving: Boolean = false,
    val expenseTarget: ExpenseTarget = ExpenseTarget.Regular,
    val date: LocalDate = LocalDate.now(),
    val editingExpense: ExpenseEntry? = null
) {
    sealed interface ExpenseTarget {
        data object Regular : ExpenseTarget

        data class EventExpense(
            val selectedEventId: Long? = null,
            val formState: FormState = FormState.SelectingEvent
        ) : ExpenseTarget {
            sealed interface FormState {
                data object SelectingEvent : FormState
                data class CreatingEvent(
                    val name: String = "",
                    val currency: String = "",
                    val startDate: LocalDate? = null,
                    val endDate: LocalDate? = null,
                    @StringRes val nameError: Int? = null,
                    @StringRes val currencyError: Int? = null,
                    @StringRes val dateError: Int? = null
                ) : FormState
            }
        }
    }
}

class SharedAddExpenseViewModel(
    private val addExpense: AddExpenseUseCase,
    private val updateExpense: UpdateExpenseUseCase,
    private val getAllCategories: GetAllCategoriesUseCase,
    private val getAllEvents: GetAllEventsUseCase,
    private val getSettings: GetSettingsUseCase,
    private val addEvent: AddEventUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getAllCategories(),
                getAllEvents(),
                getSettings()
            ) { categories, events, settings ->
                Triple(categories, events, settings)
            }.collect { (categories, events, settings) ->
                _uiState.update { state ->
                    state.copy(
                        categories = categories,
                        events = events,
                        defaultCurrency = settings.defaultCurrency
                    )
                }
            }
        }
    }

    fun openSheet() { _uiState.update { it.copy(isSheetOpen = true) } }

    fun closeSheet() {
        _uiState.update { state ->
            state.copy(
                isSheetOpen = false,
                amount = "",
                description = "",
                selectedCategoryId = null,
                amountError = null,
                isSaving = false,
                expenseTarget = AddExpenseUiState.ExpenseTarget.Regular,
                date = LocalDate.now(),
                editingExpense = null
            )
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amount = value, amountError = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onCategorySelected(id: Long?) {
        _uiState.update { it.copy(selectedCategoryId = id) }
    }

    fun onDateChange(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onEventExpenseToggle(isEvent: Boolean) {
        _uiState.update {
            it.copy(
                expenseTarget = if (isEvent) AddExpenseUiState.ExpenseTarget.EventExpense()
                else AddExpenseUiState.ExpenseTarget.Regular
            )
        }
    }

    fun onEventSelected(id: Long?) {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            state.copy(expenseTarget = target.copy(selectedEventId = id))
        }
    }

    fun onShowNewEventForm() {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            state.copy(
                expenseTarget = target.copy(
                    formState = AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent(
                        currency = state.defaultCurrency
                    )
                )
            )
        }
    }

    fun onCancelNewEvent() {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            state.copy(
                expenseTarget = target.copy(
                    formState = AddExpenseUiState.ExpenseTarget.EventExpense.FormState.SelectingEvent
                )
            )
        }
    }

    fun onNewEventNameChange(value: String) {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent ?: return@update state
            state.copy(expenseTarget = target.copy(formState = form.copy(name = value, nameError = null)))
        }
    }

    fun onNewEventCurrencyChange(value: String) {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent ?: return@update state
            state.copy(expenseTarget = target.copy(formState = form.copy(currency = value, currencyError = null)))
        }
    }

    fun onNewEventStartDateChange(date: LocalDate) {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent ?: return@update state
            state.copy(expenseTarget = target.copy(formState = form.copy(startDate = date, dateError = null)))
        }
    }

    fun onNewEventEndDateChange(date: LocalDate) {
        _uiState.update { state ->
            val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update state
            val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent ?: return@update state
            state.copy(expenseTarget = target.copy(formState = form.copy(endDate = date, dateError = null)))
        }
    }

    fun createNewEvent() {
        val state = _uiState.value
        val target = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return
        val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent ?: return

        var hasError = false
        var updatedForm = form

        if (form.name.isBlank()) {
            updatedForm = updatedForm.copy(nameError = R.string.error_name_required)
            hasError = true
        }
        if (form.currency.isBlank()) {
            updatedForm = updatedForm.copy(currencyError = R.string.error_currency_required)
            hasError = true
        }
        if (form.startDate == null) {
            updatedForm = updatedForm.copy(dateError = R.string.error_start_date_required)
            hasError = true
        }
        if (form.endDate == null && !hasError) {
            updatedForm = updatedForm.copy(dateError = R.string.error_end_date_required)
            hasError = true
        }
        if (form.startDate != null && form.endDate != null && form.endDate.isBefore(form.startDate)) {
            updatedForm = updatedForm.copy(dateError = R.string.error_end_date_before_start)
            hasError = true
        }

        if (hasError) {
            _uiState.update { s ->
                val t = s.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update s
                s.copy(expenseTarget = t.copy(formState = updatedForm))
            }
            return
        }

        viewModelScope.launch {
            val newId = addEvent(
                name = form.name.trim(),
                currency = form.currency.trim().uppercase(),
                startDate = form.startDate!!,
                endDate = form.endDate!!
            )
            _uiState.update { s ->
                val t = s.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense ?: return@update s
                s.copy(
                    expenseTarget = t.copy(
                        selectedEventId = newId,
                        formState = AddExpenseUiState.ExpenseTarget.EventExpense.FormState.SelectingEvent
                    )
                )
            }
        }
    }

    fun openSheetForEdit(expense: ExpenseEntry) {
        _uiState.update { current ->
            current.copy(
                isSheetOpen = true,
                editingExpense = expense,
                amount = expense.amount.toBigDecimal().stripTrailingZeros().toPlainString(),
                description = expense.description,
                date = expense.date,
                selectedCategoryId = expense.categoryId,
                amountError = null,
                isSaving = false,
                expenseTarget = if (expense.eventId != null)
                    AddExpenseUiState.ExpenseTarget.EventExpense(selectedEventId = expense.eventId)
                else
                    AddExpenseUiState.ExpenseTarget.Regular
            )
        }
    }

    fun saveExpense() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(amountError = R.string.error_invalid_amount) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val eventTarget = state.expenseTarget as? AddExpenseUiState.ExpenseTarget.EventExpense
            val eventId = eventTarget?.selectedEventId
            val currency = if (eventId != null) {
                state.events.find { it.id == eventId }?.currency ?: state.defaultCurrency
            } else {
                state.defaultCurrency
            }
            val existing = state.editingExpense
            if (existing != null) {
                updateExpense(
                    existing.copy(
                        amount = amount,
                        currency = currency,
                        date = state.date,
                        description = state.description.trim(),
                        categoryId = state.selectedCategoryId
                    )
                )
            } else {
                addExpense(
                    amount = amount,
                    currency = currency,
                    date = state.date,
                    description = state.description.trim(),
                    categoryId = state.selectedCategoryId,
                    eventId = eventId
                )
            }
            closeSheet()
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                SharedAddExpenseViewModel(
                    container.addExpense,
                    container.updateExpense,
                    container.getAllCategories,
                    container.getAllEvents,
                    container.getSettings,
                    container.addEvent
                )
            }
        }
    }
}
