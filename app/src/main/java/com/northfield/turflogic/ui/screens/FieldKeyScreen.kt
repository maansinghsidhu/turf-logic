package com.northfield.turflogic.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.R
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.AuricleType
import com.northfield.turflogic.domain.GrowthHabit
import com.northfield.turflogic.domain.HerbicideSafetyLevel
import com.northfield.turflogic.domain.LiguleType
import com.northfield.turflogic.domain.VernationType
import com.northfield.turflogic.domain.WeedAiAnalysis
import com.northfield.turflogic.domain.WeedSafetyEvaluation
import com.northfield.turflogic.ui.KeyFilterState
import com.northfield.turflogic.ui.TurfUiState
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import java.util.Locale

@Composable
fun FieldKeyScreen(
    state: TurfUiState,
    onUpdateFilter: ((KeyFilterState) -> KeyFilterState) -> Unit,
    onLogWeedObservation: (WeedSafetyEvaluation) -> Unit,
    onRunAiScan: (Uri?) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onRunAiScan(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                modifier = Modifier.testTag("seg_weed_safety"),
            ) { Text(stringResource(R.string.key_tab_weeds)) }
            SegmentedButton(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                modifier = Modifier.testTag("seg_botanical_key"),
            ) { Text(stringResource(R.string.key_tab_botanical)) }
            SegmentedButton(
                selected = selectedSection == 2,
                onClick = { selectedSection = 2 },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                modifier = Modifier.testTag("seg_ai_weed_id"),
            ) { Text(stringResource(R.string.key_tab_ai_id)) }
        }

        when (selectedSection) {
            0 -> WeedSafetySection(
                state = state,
                onSearchChange = { q -> onUpdateFilter { it.copy(weedSearchQuery = q) } },
                onLogWeed = onLogWeedObservation,
            )
            1 -> BotanicalKeySection(state = state, onUpdateFilter = onUpdateFilter)
            else -> AiWeedScannerSection(
                state = state,
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onRunPreviewScan = { onRunAiScan(null) },
                onOpenPaywall = onOpenPaywall,
            )
        }
        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Composable
private fun WeedSafetySection(
    state: TurfUiState,
    onSearchChange: (String) -> Unit,
    onLogWeed: (WeedSafetyEvaluation) -> Unit,
) {
    val activeCultivar = state.activeZone.cultivar()
    OutlinedTextField(
        value = state.keyFilter.weedSearchQuery,
        onValueChange = onSearchChange,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        label = { Text(stringResource(R.string.key_search_weeds_hint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("input_weed_search"),
    )
    Text(
        text = stringResource(
            R.string.key_safety_context_fmt,
            activeCultivar.displayName,
            state.preferences.soilTempF.toInt(),
        ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    if (state.weedEvaluations.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.key_no_weeds_matched), modifier = Modifier.padding(14.dp))
        }
    } else {
        state.weedEvaluations.forEach { eval ->
            WeedEvaluationCard(eval = eval, onLogWeed = { onLogWeed(eval) })
        }
    }
}

@Composable
private fun WeedEvaluationCard(
    eval: WeedSafetyEvaluation,
    onLogWeed: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val palette = LocalTurfPalette.current
    val (badgeBg, badgeFg, badgeRes) = when (eval.safetyLevel) {
        HerbicideSafetyLevel.TURF_SAFE ->
            Triple(colors.primaryContainer, colors.onPrimaryContainer, R.string.safety_turf_safe)
        HerbicideSafetyLevel.CAUTION_SPOT ->
            Triple(palette.warningContainer, palette.onWarningContainer, R.string.safety_caution_spot)
        HerbicideSafetyLevel.DO_NOT_APPLY ->
            Triple(colors.errorContainer, colors.onErrorContainer, R.string.safety_do_not_apply)
    }

    Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = eval.weed.commonName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${eval.weed.botanicalName} · ${eval.weed.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(color = badgeBg, shape = MaterialTheme.shapes.small) {
                    Text(
                        text = stringResource(badgeRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("badge_safety_${eval.weed.id}"),
                    )
                }
            }
            Text(
                text = eval.weed.keyTraits,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.key_recommended_active_fmt, eval.recommendedActive),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(text = eval.safetyReason, style = MaterialTheme.typography.bodySmall, color = badgeFg)
            OutlinedButton(onClick = onLogWeed, modifier = Modifier.testTag("btn_log_weed_${eval.weed.id}")) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Text(text = stringResource(R.string.btn_log_weed_check), modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun BotanicalKeySection(
    state: TurfUiState,
    onUpdateFilter: ((KeyFilterState) -> KeyFilterState) -> Unit,
) {
    val filter = state.keyFilter
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TraitFilterRow(
                title = stringResource(R.string.botanical_ligule_title),
                options = LiguleType.entries,
                selected = filter.ligule,
                labelOf = { it.name.replace("_", " ") },
                onToggle = { l -> onUpdateFilter { it.copy(ligule = if (it.ligule == l) null else l) } },
            )
            TraitFilterRow(
                title = stringResource(R.string.botanical_vernation_title),
                options = VernationType.entries,
                selected = filter.vernation,
                labelOf = { it.name },
                onToggle = { v -> onUpdateFilter { it.copy(vernation = if (it.vernation == v) null else v) } },
            )
            TraitFilterRow(
                title = stringResource(R.string.botanical_auricle_title),
                options = AuricleType.entries,
                selected = filter.auricle,
                labelOf = { it.name },
                onToggle = { a -> onUpdateFilter { it.copy(auricle = if (it.auricle == a) null else a) } },
            )
            TraitFilterRow(
                title = stringResource(R.string.botanical_habit_title),
                options = GrowthHabit.entries,
                selected = filter.habit,
                labelOf = { it.name },
                onToggle = { h -> onUpdateFilter { it.copy(habit = if (it.habit == h) null else h) } },
            )
        }
    }
    state.matchedCultivars.forEach { cultivar ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${cultivar.displayName} (${cultivar.seasonType.name.replace("_", " ")})",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = cultivar.leafTipNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.botanical_specs_fmt,
                        "${cultivar.mowMinInches}–${cultivar.mowMaxInches}",
                        String.format(Locale.US, "%.1f", cultivar.annualMaxNPer1000),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> TraitFilterRow(
    title: String,
    options: List<T>,
    selected: T?,
    labelOf: (T) -> String,
    onToggle: (T) -> Unit,
) {
    Text(text = title, style = MaterialTheme.typography.labelLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { opt ->
            FilterChip(
                selected = selected == opt,
                onClick = { onToggle(opt) },
                label = { Text(labelOf(opt)) },
            )
        }
    }
}

@Composable
private fun AiWeedScannerSection(
    state: TurfUiState,
    onPickPhoto: () -> Unit,
    onRunPreviewScan: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.ai_scanner_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.ai_scanner_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AiScannerButtons(
                isPro = state.tier == AppTier.PRO,
                isBusy = state.isAiAnalyzing,
                onPickPhoto = onPickPhoto,
                onRunPreviewScan = onRunPreviewScan,
                onOpenPaywall = onOpenPaywall,
            )
            if (state.isAiAnalyzing) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.ai_analyzing_label))
                }
            }
            state.latestAiResult?.let { AiResultCard(res = it) }
        }
    }
}

@Composable
private fun AiScannerButtons(
    isPro: Boolean,
    isBusy: Boolean,
    onPickPhoto: () -> Unit,
    onRunPreviewScan: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    if (isPro) {
        Button(
            onClick = onPickPhoto,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().testTag("btn_pick_weed_photo"),
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
            Text(text = stringResource(R.string.btn_pick_photo_gemini), modifier = Modifier.padding(start = 8.dp))
        }
        OutlinedButton(
            onClick = onRunPreviewScan,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().testTag("btn_run_ai_sample_scan"),
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null)
            Text(text = stringResource(R.string.btn_run_sample_ai_check), modifier = Modifier.padding(start = 8.dp))
        }
    } else {
        Button(
            onClick = onOpenPaywall,
            modifier = Modifier.fillMaxWidth().testTag("btn_unlock_ai_pro"),
        ) {
            Icon(Icons.Default.Lock, contentDescription = null)
            Text(text = stringResource(R.string.btn_unlock_ai_pro), modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun AiResultCard(res: WeedAiAnalysis) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("card_ai_result"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "${res.identifiedName} (${res.confidencePercent}%)",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = res.botanicalName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = res.diagnosticClues, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.key_recommended_active_fmt, res.safeControlOption),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = res.turfSafetyStatus,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
