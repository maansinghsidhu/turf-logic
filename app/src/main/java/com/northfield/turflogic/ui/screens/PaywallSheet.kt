package com.northfield.turflogic.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.R
import com.northfield.turflogic.data.billing.ProOfferUi
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import com.northfield.turflogic.ui.theme.TurfMonoStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    tier: AppTier,
    offers: List<ProOfferUi>,
    proPreviewEnabled: Boolean,
    onSelectOffer: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val colors = MaterialTheme.colorScheme
    val palette = LocalTurfPalette.current

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.paywall_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.paywall_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_paywall"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            ProBenefitRow(stringResource(R.string.paywall_benefit_ai))
            ProBenefitRow(stringResource(R.string.paywall_benefit_zones))
            ProBenefitRow(stringResource(R.string.paywall_benefit_pdf))
            ProBenefitRow(stringResource(R.string.paywall_benefit_sync))

            offers.forEach { offer ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = if (offer.isBestValue) {
                        BorderStroke(2.dp, palette.harvestBrass)
                    } else {
                        BorderStroke(1.dp, colors.outlineVariant)
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (offer.isBestValue) {
                            colors.secondaryContainer.copy(alpha = 0.45f)
                        } else {
                            colors.surfaceContainerLow
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                )
                                if (offer.isBestValue) {
                                    Surface(
                                        color = palette.harvestBrass,
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.paywall_best_value),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onHarvestBrass,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${offer.formattedPrice} ${offer.periodLabel}",
                                style = TurfMonoStyle.copy(fontWeight = FontWeight.Bold),
                                color = colors.primary,
                            )
                        }
                        Button(
                            onClick = {
                                if (activity != null) {
                                    onSelectOffer(activity, offer.productId)
                                }
                            },
                            modifier = Modifier.testTag("btn_buy_${offer.productId}"),
                        ) {
                            Text(stringResource(R.string.paywall_select_plan))
                        }
                    }
                }
            }

            Surface(
                color = colors.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_pro_preview_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.settings_pro_preview_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = proPreviewEnabled,
                        onCheckedChange = onToggleProPreview,
                        modifier = Modifier.testTag("switch_paywall_pro_preview"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.paywall_restore))
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = if (tier == AppTier.PRO) {
                            stringResource(R.string.btn_done)
                        } else {
                            stringResource(R.string.paywall_continue_free)
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProBenefitRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
