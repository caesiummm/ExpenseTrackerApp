package com.example.expensetrackerapp.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapp.ExpenseTrackerApp
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.domain.model.ColorPalette
import com.example.expensetrackerapp.domain.model.ExportFormat
import com.example.expensetrackerapp.presentation.theme.paletteDisplayColor

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val container = (context.applicationContext as ExpenseTrackerApp).container
    val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container))
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        SettingsUiState.Loading -> Box(Modifier.fillMaxSize()) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        }
        is SettingsUiState.Ready -> {
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(state.exportState) {
                when (val exportState = state.exportState) {
                    is ExportState.Success -> {
                        snackbarHostState.showSnackbar(context.getString(R.string.export_success, exportState.filePath))
                        vm.clearExportState()
                    }
                    is ExportState.Error -> {
                        snackbarHostState.showSnackbar(context.getString(R.string.export_failed, exportState.message))
                        vm.clearExportState()
                    }
                    else -> {}
                }
            }

            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        SettingsSectionHeader(stringResource(R.string.settings_currency))
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.currencyInput,
                                onValueChange = vm::onCurrencyInputChange,
                                label = { Text(stringResource(R.string.default_currency_label)) },
                                placeholder = { Text(stringResource(R.string.currency_placeholder)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(onClick = vm::saveCurrency, enabled = state.currencyInput.length == 3) {
                                Text(stringResource(R.string.save))
                            }
                        }
                    }

                    item {
                        SettingsSectionHeader(stringResource(R.string.settings_appearance))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.color_palette),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        PalettePicker(
                            currentPalette = state.colorPalette,
                            onPaletteSelected = vm::setColorPalette
                        )
                    }

                    item {
                        SettingsSectionHeader(stringResource(R.string.settings_export_data))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.export_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { vm.export(context, ExportFormat.CSV) },
                                enabled = state.exportState !is ExportState.InProgress
                            ) {
                                if (state.exportState is ExportState.InProgress) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(stringResource(R.string.export_csv))
                                }
                            }
                            OutlinedButton(
                                onClick = { vm.export(context, ExportFormat.JSON) },
                                enabled = state.exportState !is ExportState.InProgress
                            ) {
                                Text(stringResource(R.string.export_json))
                            }
                        }
                    }

                    item { Spacer(Modifier.height(88.dp)) }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun PalettePicker(
    currentPalette: ColorPalette,
    onPaletteSelected: (ColorPalette) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ColorPalette.entries.forEach { palette ->
            val color = paletteDisplayColor(palette)
            val isSelected = palette == currentPalette
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onPaletteSelected(palette) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.selected_content_desc),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = palette.displayName,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
