package com.northfield.turflogic.ui.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.BuildConfig
import com.northfield.turflogic.R
import com.northfield.turflogic.data.local.ThemePreference
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.TurfCultivar
import com.northfield.turflogic.ui.TurfUiState

@Composable
fun SettingsScreen(
    state: TurfUiState,
    onSelectZone: (String) -> Unit,
    onAddZone: (String, TurfCultivar, Double) -> Unit,
    onDeleteZone: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onToggleMetric: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectThemeMode: (ThemePreference) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloudNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddZoneDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ProTierCard(
            state = state,
            onOpenPaywall = onOpenPaywall,
            onToggleProPreview = onToggleProPreview,
        )

        ZonesCard(
            state = state,
            onSelectZone = onSelectZone,
            onDeleteZone = onDeleteZone,
            onRequestAddZone = { showAddZoneDialog = true },
        )

        CloudSyncCard(
            state = state,
            onSignInGoogle = onSignInGoogle,
            onSignOutGoogle = onSignOutGoogle,
            onSyncCloudNow = onSyncCloudNow,
        )

        PreferencesCard(
            state = state,
            onToggleMetric = onToggleMetric,
            onToggleDynamicColor = onToggleDynamicColor,
            onSelectThemeMode = onSelectThemeMode,
        )

        AboutPrivacyCard()
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showAddZoneDialog) {
        AddZoneDialog(
            onConfirm = { name, cultivar, area ->
                onAddZone(name, cultivar, area)
                showAddZoneDialog = false
            },
            onDismiss = { showAddZoneDialog = false },
        )
    }
}

@Composable
private fun ProTierCard(
    state: TurfUiState,
    onOpenPaywall: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    val isPro = state.tier == AppTier.PRO
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPro) {
                            stringResource(R.string.settings_pro_active)
                        } else {
                            stringResource(R.string.settings_free_active)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.testTag("txt_tier_status"),
                    )
                    Text(
                        text = stringResource(R.string.paywall_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }

            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_open_paywall"),
            ) {
                Text(
                    if (isPro) {
                        stringResource(R.string.btn_manage_pro)
                    } else {
                        stringResource(R.string.btn_upgrade_pro)
                    },
                )
            }

            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_pro_preview_title),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_pro_preview_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.preferences.proPreviewEnabled,
                        onCheckedChange = onToggleProPreview,
                        modifier = Modifier.testTag("switch_pro_preview"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZonesCard(
    state: TurfUiState,
    onSelectZone: (String) -> Unit,
    onDeleteZone: (String) -> Unit,
    onRequestAddZone: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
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
                    text = stringResource(R.string.settings_zones_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(
                    onClick = onRequestAddZone,
                    modifier = Modifier.testTag("btn_add_zone"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(
                        text = stringResource(R.string.btn_add_zone),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }

            state.zones.forEach { zone ->
                val selected = zone.id == state.activeZone.id
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = MaterialTheme.shapes.medium,
                    onClick = { onSelectZone(zone.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("row_zone_${zone.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = zone.name,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${zone.cultivar().displayName} · ${zone.areaSqFt.toInt()} sq ft",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (state.zones.size > 1) {
                            IconButton(onClick = { onDeleteZone(zone.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.cd_delete_zone),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: TurfUiState,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloudNow: () -> Unit,
) {
    val activity = LocalActivity.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.CloudDone, contentDescription = null)
                Text(
                    text = stringResource(R.string.settings_sync_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = state.cloudState.statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("txt_cloud_status"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!state.cloudState.isSignedIn) {
                    OutlinedButton(
                        onClick = { if (activity != null) onSignInGoogle(activity) },
                        enabled = !state.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.btn_google_sign_in))
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        enabled = !state.isSyncing,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.btn_sign_out))
                    }
                }
                Button(
                    onClick = onSyncCloudNow,
                    enabled = !state.isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_sync_now"),
                ) {
                    Text(stringResource(R.string.btn_sync_now))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferencesCard(
    state: TurfUiState,
    onToggleMetric: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectThemeMode: (ThemePreference) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_display_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_metric_units),
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.useMetric,
                    onCheckedChange = onToggleMetric,
                    modifier = Modifier.testTag("switch_metric_units"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.preferences.dynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = state.preferences.themeMode == mode,
                        onClick = { onSelectThemeMode(mode) },
                        label = { Text(mode.name) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutPrivacyCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_privacy_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.settings_privacy_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AddZoneDialog(
    onConfirm: (String, TurfCultivar, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("4000") }
    var cultivarName by rememberSaveable { mutableStateOf(TurfCultivar.BERMUDA.name) }
    val cultivar = TurfCultivar.valueOf(cultivarName)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_add_zone_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_zone_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_zone_name"),
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.label_lawn_area_sqft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_zone_area"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TurfCultivar.entries.forEach { item ->
                        FilterChip(
                            selected = item == cultivar,
                            onClick = { cultivarName = item.name },
                            label = { Text(item.displayName) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name, cultivar, area.toDoubleOrNull() ?: 4000.0)
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_add_zone"),
            ) {
                Text(stringResource(R.string.btn_save))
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
