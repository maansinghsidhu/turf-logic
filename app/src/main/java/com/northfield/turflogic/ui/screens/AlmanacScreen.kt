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
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.ui.TurfUiState
import com.northfield.turflogic.ui.components.SoilTempGaugeCanvas
import com.northfield.turflogic.ui.theme.TurfMonoStyle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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
    var pendingDelete by remember { mutableStateOf<ApplicationLogEntity?>(null) }
    val useMetric = state.preferences.useMetric
    val soilTempDisplay = if (useMetric) {
        "${TurfAgronomyEngine.fahrenheitToCelsius(state.preferences.soilTempF).toInt()}°C"
    } else {
        "${state.preferences.soilTempF.toInt()}°F"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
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
                        modifier = Modifier
                            .padding(12.dp)
                            .testTag("txt_soil_advice"),
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.almanac_calendar_title_fmt,
                        state.activeZone.cultivar().displayName,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                state.seasonalCalendar.forEach { month ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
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
                            Text(
                                text = month.primaryAction,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = stringResource(
                                    R.string.almanac_mow_target_fmt,
                                    month.mowHeightText,
                                    String.format("%.2f", month.nitrogenTargetLbs),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        ApplicationHistoryCard(
            state = state,
            onExportCsv = onExportCsv,
            onExportPdf = onExportPdf,
            onRequestDelete = { pendingDelete = it },
            onOpenDial = onOpenDial,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    pendingDelete?.let { target ->
        ConfirmDeleteApplicationDialog(
            productName = target.productName,
            onConfirm = {
                onDeleteApplication(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.almanac_history_title),
                style = MaterialTheme.typography.titleMedium,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Text(
                        text = stringResource(R.string.btn_export_csv),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                Button(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_pdf"),
                ) {
                    Icon(
                        imageVector = if (state.tier == AppTier.PRO) {
                            Icons.Default.Description
                        } else {
                            Icons.Default.Lock
                        },
                        contentDescription = null,
                    )
                    Text(
                        text = stringResource(R.string.btn_export_pdf),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }

            if (state.activeZoneApplications.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_applications_state"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_history_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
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
            } else {
                state.activeZoneApplications.forEach { entry ->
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
                                Text(
                                    text = entry.productName,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${formatter.format(Instant.ofEpochMilli(entry.appliedAtEpochMs))} · " +
                                        "${String.format("%.2f", entry.targetNPer1000)} lb N/1k · " +
                                        "Dial ${entry.spreaderSetting}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onRequestDelete(entry) },
                                modifier = Modifier.testTag("btn_delete_app_${entry.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.cd_delete_application),
                                )
                            }
                        }
                    }
                }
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
