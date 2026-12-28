package com.northfield.turflogic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.R
import com.northfield.turflogic.domain.ApplicationCategory
import com.northfield.turflogic.domain.NpkPreset
import com.northfield.turflogic.domain.SpreaderModel
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.domain.TurfCatalog
import com.northfield.turflogic.domain.TurfCultivar
import com.northfield.turflogic.ui.TurfUiState
import com.northfield.turflogic.ui.components.NpkSpreaderDialCanvas
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import com.northfield.turflogic.ui.theme.TurfMonoStyle
import java.util.Locale

@Composable
fun DialScreen(
    state: TurfUiState,
    onTargetNChange: (Double) -> Unit,
    onApplyPreset: (NpkPreset) -> Unit,
    onUpdateBagRatio: (Double, Double, Double, Double) -> Unit,
    onUpdateZone: (TurfCultivar, Double, SpreaderModel) -> Unit,
    onLogApplication: (String, ApplicationCategory, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogDialog by rememberSaveable { mutableStateOf(false) }
    val cultivar = state.activeZone.cultivar()
    val useMetric = state.preferences.useMetric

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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NpkSpreaderDialCanvas(
                    targetNPer1000 = state.preferences.targetNPer1000,
                    annualCapFraction = state.npkResult.annualCapFraction,
                    projectedAnnualN = state.npkResult.projectedAnnualNPer1000,
                    maxAnnualN = cultivar.annualMaxNPer1000,
                    isCapExceeded = state.npkResult.isCapExceeded,
                    isNearCapWarning = state.npkResult.isNearCapWarning,
                    spreaderSetting = state.npkResult.spreaderSetting,
                    useMetric = useMetric,
                    onTargetNChange = onTargetNChange,
                )
                AnnualNitrogenGuardrailBanner(state = state)
            }
        }

        NpkMetricsStrip(state = state, useMetric = useMetric)

        NpkBagInputCard(
            nPct = state.preferences.nPercent,
            pPct = state.preferences.pPercent,
            kPct = state.preferences.kPercent,
            bagLbs = state.preferences.bagWeightLbs,
            useMetric = useMetric,
            onApplyPreset = onApplyPreset,
            onUpdateBagRatio = onUpdateBagRatio,
        )

        CultivarAndAreaCard(
            activeCultivar = cultivar,
            areaSqFt = state.activeZone.areaSqFt,
            spreaderModel = state.activeZone.spreaderModel(),
            useMetric = useMetric,
            onUpdateZone = onUpdateZone,
        )

        Button(
            onClick = { showLogDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_log_application"),
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null)
            Text(
                text = stringResource(R.string.btn_log_application),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showLogDialog) {
        LogApplicationDialog(
            state = state,
            onConfirm = { name, cat, notes ->
                onLogApplication(name, cat, notes)
                showLogDialog = false
            },
            onDismiss = { showLogDialog = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CultivarAndAreaCard(
    activeCultivar: TurfCultivar,
    areaSqFt: Double,
    spreaderModel: SpreaderModel,
    useMetric: Boolean,
    onUpdateZone: (TurfCultivar, Double, SpreaderModel) -> Unit,
) {
    val displayedArea = if (useMetric) {
        TurfAgronomyEngine.sqFtToSqM(areaSqFt).toInt().toString()
    } else {
        areaSqFt.toInt().toString()
    }
    var areaText by remember(areaSqFt, useMetric) { mutableStateOf(displayedArea) }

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
                text = stringResource(R.string.dial_cultivar_label),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TurfCultivar.entries.forEach { item ->
                    FilterChip(
                        selected = item == activeCultivar,
                        onClick = { onUpdateZone(item, areaSqFt, spreaderModel) },
                        label = { Text(item.displayName) },
                        modifier = Modifier.testTag("chip_cultivar_${item.name}"),
                    )
                }
            }
            OutlinedTextField(
                value = areaText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }
                    areaText = filtered
                    filtered.toDoubleOrNull()?.let { v ->
                        val sqFt = if (useMetric) TurfAgronomyEngine.sqMToSqFt(v) else v
                        if (sqFt >= 100.0) {
                            onUpdateZone(activeCultivar, sqFt, spreaderModel)
                        }
                    }
                },
                label = {
                    Text(
                        if (useMetric) {
                            stringResource(R.string.label_lawn_area_sqm)
                        } else {
                            stringResource(R.string.label_lawn_area_sqft)
                        },
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_lawn_area"),
            )
            Text(
                text = stringResource(R.string.label_spreader_model),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SpreaderModel.entries.forEach { model ->
                    FilterChip(
                        selected = model == spreaderModel,
                        onClick = { onUpdateZone(activeCultivar, areaSqFt, model) },
                        label = { Text(model.displayName) },
                        modifier = Modifier.testTag("chip_spreader_${model.name}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnualNitrogenGuardrailBanner(state: TurfUiState) {
    val palette = LocalTurfPalette.current
    val colors = MaterialTheme.colorScheme
    val res = state.npkResult
    val bgColor = when {
        res.isCapExceeded -> colors.errorContainer
        res.isNearCapWarning -> palette.warningContainer
        else -> colors.primaryContainer.copy(alpha = 0.55f)
    }
    val fgColor = when {
        res.isCapExceeded -> colors.onErrorContainer
        res.isNearCapWarning -> palette.onWarningContainer
        else -> colors.onPrimaryContainer
    }
    val msg = when {
        res.isCapExceeded -> stringResource(
            R.string.guardrail_exceeded,
            String.format(Locale.US, "%.2f", res.projectedAnnualNPer1000),
            String.format(Locale.US, "%.1f", state.activeZone.cultivar().annualMaxNPer1000),
        )
        res.isNearCapWarning -> stringResource(
            R.string.guardrail_warning,
            String.format(Locale.US, "%.2f", res.remainingAnnualNPer1000),
        )
        else -> stringResource(
            R.string.guardrail_ok,
            String.format(Locale.US, "%.2f", res.remainingAnnualNPer1000),
        )
    }

    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("banner_nitrogen_guardrail"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (res.isCapExceeded || res.isNearCapWarning) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = fgColor)
            }
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = fgColor,
            )
        }
    }
}

@Composable
private fun NpkMetricsStrip(state: TurfUiState, useMetric: Boolean) {
    val res = state.npkResult
    val totalDisplay = if (useMetric) {
        String.format(Locale.US, "%.1f kg", res.totalProductKg)
    } else {
        String.format(Locale.US, "%.1f lb", res.totalProductLbs)
    }
    val rateDisplay = if (useMetric) {
        String.format(Locale.US, "%.2f kg/100m²", res.productKgPer100SqM)
    } else {
        String.format(Locale.US, "%.2f lb/1k", res.productLbsPer1000)
    }
    val bagsDisplay = String.format(Locale.US, "%.2f (%d)", res.bagsNeeded, res.wholeBagsToBuy)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MetricMiniCard(
            title = stringResource(R.string.metric_total_product),
            value = totalDisplay,
            tag = "txt_total_product",
            modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
            title = stringResource(R.string.metric_bag_rate),
            value = rateDisplay,
            tag = "txt_bag_rate",
            modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
            title = stringResource(R.string.metric_bags_needed),
            value = bagsDisplay,
            tag = "txt_bags_needed",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MetricMiniCard(
    title: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = TurfMonoStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NpkBagInputCard(
    nPct: Double,
    pPct: Double,
    kPct: Double,
    bagLbs: Double,
    useMetric: Boolean,
    onApplyPreset: (NpkPreset) -> Unit,
    onUpdateBagRatio: (Double, Double, Double, Double) -> Unit,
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
            Text(
                text = stringResource(R.string.dial_npk_presets_label),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TurfCatalog.npkPresets.forEach { preset ->
                    val selected = nPct.toInt() == preset.nPercent.toInt() &&
                        pPct.toInt() == preset.pPercent.toInt() &&
                        kPct.toInt() == preset.kPercent.toInt()
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyPreset(preset) },
                        label = { Text(preset.label) },
                        modifier = Modifier.testTag("chip_npk_${preset.label}"),
                    )
                }
            }
            NpkRatioInputsRow(
                nPct = nPct,
                pPct = pPct,
                kPct = kPct,
                bagLbs = bagLbs,
                useMetric = useMetric,
                onUpdateBagRatio = onUpdateBagRatio,
            )
        }
    }
}

@Composable
private fun NpkRatioInputsRow(
    nPct: Double,
    pPct: Double,
    kPct: Double,
    bagLbs: Double,
    useMetric: Boolean,
    onUpdateBagRatio: (Double, Double, Double, Double) -> Unit,
) {
    var nText by remember(nPct) { mutableStateOf(nPct.toInt().toString()) }
    var pText by remember(pPct) { mutableStateOf(pPct.toInt().toString()) }
    var kText by remember(kPct) { mutableStateOf(kPct.toInt().toString()) }
    val bagVal = if (useMetric) (bagLbs * TurfAgronomyEngine.LBS_TO_KG).toInt() else bagLbs.toInt()
    var bagText by remember(bagLbs, useMetric) { mutableStateOf(bagVal.toString()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = nText,
                onValueChange = { raw ->
                    nText = raw.filter { it.isDigit() }
                    nText.toDoubleOrNull()?.let { onUpdateBagRatio(it, pPct, kPct, bagLbs) }
                },
                label = { Text(stringResource(R.string.label_n_pct)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_n_pct"),
            )
            OutlinedTextField(
                value = pText,
                onValueChange = { raw ->
                    pText = raw.filter { it.isDigit() }
                    pText.toDoubleOrNull()?.let { onUpdateBagRatio(nPct, it, kPct, bagLbs) }
                },
                label = { Text(stringResource(R.string.label_p_pct)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_p_pct"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = kText,
                onValueChange = { raw ->
                    kText = raw.filter { it.isDigit() }
                    kText.toDoubleOrNull()?.let { onUpdateBagRatio(nPct, pPct, it, bagLbs) }
                },
                label = { Text(stringResource(R.string.label_k_pct)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_k_pct"),
            )
            OutlinedTextField(
                value = bagText,
                onValueChange = { raw ->
                    bagText = raw.filter { it.isDigit() }
                    bagText.toDoubleOrNull()?.let { v ->
                        val lbs = if (useMetric) v / TurfAgronomyEngine.LBS_TO_KG else v
                        if (lbs >= 1.0) onUpdateBagRatio(nPct, pPct, kPct, lbs)
                    }
                },
                label = {
                    Text(stringResource(if (useMetric) R.string.label_bag_kg else R.string.label_bag_lbs))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_bag_weight"),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
private fun LogApplicationDialog(
    state: TurfUiState,
    onConfirm: (String, ApplicationCategory, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val defaultName = "${state.preferences.nPercent.toInt()}-" +
        "${state.preferences.pPercent.toInt()}-" +
        "${state.preferences.kPercent.toInt()} Granular"
    var productName by rememberSaveable { mutableStateOf(defaultName) }
    var notes by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf(ApplicationCategory.FERTILIZER.name) }
    val category = ApplicationCategory.valueOf(categoryName)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_log_app_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text(stringResource(R.string.label_product_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_log_product"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ApplicationCategory.entries.forEach { item ->
                        FilterChip(
                            selected = item == category,
                            onClick = { categoryName = item.name },
                            label = { Text(item.name.replace("_", " ")) },
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.label_notes_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_log_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(productName, category, notes) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_log_app"),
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
