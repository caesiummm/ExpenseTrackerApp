package com.example.expensetrackerapp.presentation.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetrackerapp.core.AppContainer
import com.example.expensetrackerapp.domain.model.Event
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import com.example.expensetrackerapp.domain.model.TrendPoint
import com.example.expensetrackerapp.domain.usecase.event.DeleteEventWithExpensesUseCase
import com.example.expensetrackerapp.domain.usecase.event.GetAllEventsUseCase
import com.example.expensetrackerapp.domain.usecase.expense.DeleteExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.expense.GetExpensesByEventUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetAvailableToSpendUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetMonthlyTrendUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetRecentExpensesUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface OverviewUiState {
    data object Loading : OverviewUiState

    data class Ready(
        val allEvents: List<Event>,
        val defaultCurrency: String,
        val viewState: ViewState
    ) : OverviewUiState {
        sealed interface ViewState {
            data class RegularExpenses(
                val availableToSpend: Double = 0.0,
                val trendPoints: List<TrendPoint> = emptyList(),
                val recentExpenses: List<ExpenseEntry> = emptyList()
            ) : ViewState

            data class EventDetail(
                val event: Event,
                val expenses: List<ExpenseEntry> = emptyList(),
                val showDeleteDialog: Boolean = false
            ) : ViewState
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class OverviewViewModel(
    private val getAvailableToSpend: GetAvailableToSpendUseCase,
    private val getMonthlyTrend: GetMonthlyTrendUseCase,
    private val getRecentExpenses: GetRecentExpensesUseCase,
    private val getAllEvents: GetAllEventsUseCase,
    private val getExpensesByEvent: GetExpensesByEventUseCase,
    private val deleteEventWithExpenses: DeleteEventWithExpensesUseCase,
    private val deleteExpense: DeleteExpenseUseCase,
    private val getSettings: GetSettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<OverviewUiState>(OverviewUiState.Loading)
    val uiState: StateFlow<OverviewUiState> = _uiState.asStateFlow()

    private val _selectedEventId = MutableStateFlow<Long?>(null)
    private var _cachedRegular = OverviewUiState.Ready.ViewState.RegularExpenses()

    init {
        viewModelScope.launch {
            combine(
                getAvailableToSpend(),
                getMonthlyTrend(),
                getRecentExpenses(),
                getAllEvents(),
                getSettings()
            ) { available, trend, recent, events, settings ->
                _cachedRegular = OverviewUiState.Ready.ViewState.RegularExpenses(
                    availableToSpend = available,
                    trendPoints = trend,
                    recentExpenses = recent
                )
                val currentReady = _uiState.value as? OverviewUiState.Ready
                val newViewState = when (val vs = currentReady?.viewState) {
                    is OverviewUiState.Ready.ViewState.EventDetail -> {
                        val refreshed = events.find { it.id == vs.event.id }
                        if (refreshed != null) vs.copy(event = refreshed) else _cachedRegular
                    }
                    else -> _cachedRegular
                }
                OverviewUiState.Ready(
                    allEvents = events,
                    defaultCurrency = settings.defaultCurrency,
                    viewState = newViewState
                )
            }.collect { state ->
                _uiState.value = state
            }
        }

        viewModelScope.launch {
            _selectedEventId.flatMapLatest { eventId ->
                if (eventId != null) getExpensesByEvent(eventId) else flowOf(emptyList())
            }.collect { expenses ->
                _uiState.update { current ->
                    val ready = current as? OverviewUiState.Ready ?: return@update current
                    val vs = ready.viewState as? OverviewUiState.Ready.ViewState.EventDetail ?: return@update current
                    ready.copy(viewState = vs.copy(expenses = expenses))
                }
            }
        }
    }

    fun onViewSelected(eventId: Long?) {
        _selectedEventId.value = eventId
        _uiState.update { current ->
            val ready = current as? OverviewUiState.Ready ?: return@update current
            if (eventId == null) {
                ready.copy(viewState = _cachedRegular)
            } else {
                val event = ready.allEvents.find { it.id == eventId } ?: return@update current
                ready.copy(viewState = OverviewUiState.Ready.ViewState.EventDetail(event = event))
            }
        }
    }

    fun deleteEventExpense(expense: ExpenseEntry) {
        viewModelScope.launch { deleteExpense(expense) }
    }

    fun requestDeleteEvent() {
        _uiState.update { current ->
            val ready = current as? OverviewUiState.Ready ?: return@update current
            val vs = ready.viewState as? OverviewUiState.Ready.ViewState.EventDetail ?: return@update current
            ready.copy(viewState = vs.copy(showDeleteDialog = true))
        }
    }

    fun cancelDeleteEvent() {
        _uiState.update { current ->
            val ready = current as? OverviewUiState.Ready ?: return@update current
            val vs = ready.viewState as? OverviewUiState.Ready.ViewState.EventDetail ?: return@update current
            ready.copy(viewState = vs.copy(showDeleteDialog = false))
        }
    }

    fun confirmDeleteEvent() {
        val ready = _uiState.value as? OverviewUiState.Ready ?: return
        val vs = ready.viewState as? OverviewUiState.Ready.ViewState.EventDetail ?: return
        viewModelScope.launch {
            deleteEventWithExpenses(vs.event)
            _selectedEventId.value = null
            _uiState.update { current ->
                val r = current as? OverviewUiState.Ready ?: return@update current
                r.copy(viewState = _cachedRegular)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                OverviewViewModel(
                    container.getAvailableToSpend,
                    container.getMonthlyTrend,
                    container.getRecentExpenses,
                    container.getAllEvents,
                    container.getExpensesByEvent,
                    container.deleteEventWithExpenses,
                    container.deleteExpense,
                    container.getSettings
                )
            }
        }
    }
}
