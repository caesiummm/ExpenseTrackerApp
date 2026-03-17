package com.example.expensetrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapp.presentation.SharedAddExpenseViewModel
import com.example.expensetrackerapp.presentation.navigation.NavGraph
import com.example.expensetrackerapp.presentation.theme.ExpenseTrackerAppTheme
import com.example.expensetrackerapp.domain.model.ColorPalette
import kotlinx.coroutines.flow.map
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ExpenseTrackerApp

        setContent {
            val sharedAddExpenseViewModel: SharedAddExpenseViewModel = viewModel(
                factory = SharedAddExpenseViewModel.factory(app.container)
            )

            val settingsFlow = app.container.settingsRepository.observeSettings()
            val colorPalette by settingsFlow
                .map { it.colorPalette }
                .collectAsStateWithLifecycle(initialValue = ColorPalette.SLATE)

            ExpenseTrackerAppTheme(colorPalette = colorPalette) {
                NavGraph(sharedAddExpenseViewModel = sharedAddExpenseViewModel)
            }
        }
    }
}
