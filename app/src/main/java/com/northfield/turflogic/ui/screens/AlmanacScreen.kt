package com.northfield.turflogic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.R
import com.northfield.turflogic.data.local.ApplicationLogEntity
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.SeasonalTaskItem
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.ui.TurfUiState
import com.northfield.turflogic.ui.components.SoilTempGaugeCanvas
import com.northfield.turflogic.ui.theme.TurfMonoStyle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlmanacScreen(
    state: TurfUiState,
    onSoilTempChange: (Double) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenDial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDelete = pendingDeleteId?.let { id ->
        state.activeZoneApplications.firstOrNull { it.id == id }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SoilTempWindowCard(state = state, onSoilTempChange = onSoilTempChange)
        SeasonalCalendarCard(
            cultivarName = state.activeZone.cultivar().displayName,
            calendar = state.seasonalCalendar,
        )
        ApplicationHistoryCard(
            state = state,
            onExportCsv = onExportCsv,
            onExportPdf = onExportPdf,
            onRequestDelete = { pendingDeleteId = it.id },
            onOpenDial = onOpenDial,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    pendingDelete?.let { target ->
        ConfirmDeleteApplicationDialog(
            productName = target.productName,
            onConfirm = {
                onDeleteApplication(target.id)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null },
        )
    }
}

@Composable
private fun SoilTempWindowCard(
    state: TurfUiState,
    onSoilTempChange: (Double) -> Unit,
) {
    val soilTempDisplay = if (state.preferences.useMetric) {
        "${TurfAgronomyEngine.fahrenheitToCelsius(state.preferences.soilTempF).toInt()}°C"
    } else {
        "${state.preferences.soilTempF.toInt()}°F"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.almanac_soil_temp_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = soilTempDisplay,
                    style = TurfMonoStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_soil_temp_readout"),
                )
            }
            SoilTempGaugeCanvas(soilTempF = state.preferences.soilTempF)
            Slider(
                value = state.preferences.soilTempF.toFloat(),
                onValueChange = { onSoilTempChange(it.toDouble()) },
                valueRange = 35f..95f,
                modifier = Modifier.testTag("slider_soil_temp"),
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = state.soilAdvice.guidanceText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp).testTag("txt_soil_advice"),
                )
            }
        }
    }
}

@Composable
private fun SeasonalCalendarCard(
    cultivarName: String,
    calendar: List<SeasonalTaskItem>,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.almanac_calendar_title_fmt, cultivarName),
                style = MaterialTheme.typography.titleMedium,
            )
            calendar.forEach { month ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (month.isActiveGrowthMonth) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = month.monthShort,
                            style = TurfMonoStyle.copy(fontWeight = FontWeight.Bold),
                            color = if (month.isActiveGrowthMonth) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = month.primaryAction, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = stringResource(
                                R.string.almanac_mow_target_fmt,
                                month.mowHeightText,
                                String.format(Locale.US, "%.2f", month.nitrogenTargetLbs),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationHistoryCard(
    state: TurfUiState,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onRequestDelete: (ApplicationLogEntity) -> Unit,
    onOpenDial: () -> Unit,
) {
    val formatter = remember {
        DateTimeFormatter.ofPattern("MMM dd, yyyy").withZone(ZoneId.systemDefault())
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.almanac_history_title),
                style = MaterialTheme.typography.titleMedium,
            )
            ExportActionsRow(isPro = state.tier == AppTier.PRO, onExportCsv = onExportCsv, onExportPdf = onExportPdf)
            if (state.activeZoneApplications.isEmpty()) {
                EmptyHistoryBox(onOpenDial = onOpenDial)
            } else {
                state.activeZoneApplications.forEach { entry ->
                    ApplicationHistoryItemRow(
                        entry = entry,
                        formattedDate = formatter.format(Instant.ofEpochMilli(entry.appliedAtEpochMs)),
                        onRequestDelete = { onRequestDelete(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportActionsRow(
    isPro: Boolean,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier.weight(1f).testTag("btn_export_csv"),
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = null)
            Text(text = stringResource(R.string.btn_export_csv), modifier = Modifier.padding(start = 6.dp))
        }
        Button(
            onClick = onExportPdf,
            modifier = Modifier.weight(1f).testTag("btn_export_pdf"),
        ) {
            Icon(
                imageVector = if (isPro) Icons.Default.Description else Icons.Default.Lock,
                contentDescription = null,
            )
            Text(text = stringResource(R.string.btn_export_pdf), modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
private fun EmptyHistoryBox(onOpenDial: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("empty_applications_state"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.empty_history_title), style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(R.string.empty_history_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onOpenDial) {
                Text(stringResource(R.string.btn_go_to_dial))
            }
        }
    }
}

@Composable
private fun ApplicationHistoryItemRow(
    entry: ApplicationLogEntity,
    formattedDate: String,
    onRequestDelete: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.productName, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "$formattedDate · ${String.format(Locale.US, "%.2f", entry.targetNPer1000)} lb N/1k · " +
                        "Dial ${entry.spreaderSetting}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier.testTag("btn_delete_app_${entry.id}"),
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete_application))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ConfirmDeleteApplicationDialog(
    productName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_delete_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_delete_body_fmt, productName),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.btn_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
