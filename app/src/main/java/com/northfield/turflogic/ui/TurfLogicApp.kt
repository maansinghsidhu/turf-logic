package com.northfield.turflogic.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.northfield.turflogic.R
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.ui.screens.AlmanacScreen
import com.northfield.turflogic.ui.screens.DialScreen
import com.northfield.turflogic.ui.screens.FieldKeyScreen
import com.northfield.turflogic.ui.screens.PaywallSheet
import com.northfield.turflogic.ui.screens.SettingsScreen
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import com.northfield.turflogic.ui.theme.TurfLogicTheme
import com.northfield.turflogic.ui.theme.TurfMonoStyle

enum class TurfDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
) {
    DIAL("dial", R.string.nav_dial, Icons.Default.Speed, "nav_dial"),
    ALMANAC("almanac", R.string.nav_almanac, Icons.Default.CalendarMonth, "nav_almanac"),
    FIELD_KEY("field_key", R.string.nav_field_key, Icons.Default.Grass, "nav_field_key"),
    SETTINGS("settings", R.string.nav_settings, Icons.Default.Settings, "nav_settings"),
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TurfLogicApp(
    viewModel: TurfLogicViewModel,
    initialRoute: String = TurfDestination.DIAL.route,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    LaunchedEffect(state.shareExportEvent) {
        val event = state.shareExportEvent
        if (event != null) {
            val (uri, mime) = event
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                context.startActivity(
                    Intent.createChooser(shareIntent, context.getString(R.string.share_report_chooser)),
                )
            }
            viewModel.clearExportEvent()
        }
    }

    TurfLogicTheme(
        themePreference = state.preferences.themeMode,
        dynamicColor = state.preferences.dynamicColor,
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: initialRoute

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = { AgronomyTopRibbon(state = state, onOpenPaywall = viewModel::openPaywall) },
            bottomBar = {
                NavigationBar {
                    TurfDestination.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(TurfDestination.DIAL.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag(dest.tag),
                        )
                    }
                }
            },
        ) { innerPadding ->
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = initialRoute,
                    modifier = Modifier.padding(innerPadding),
                ) {
                    composable(TurfDestination.DIAL.route) {
                        DialScreen(
                            state = state,
                            onTargetNChange = viewModel::updateTargetN,
                            onApplyPreset = viewModel::applyNpkPreset,
                            onUpdateBagRatio = viewModel::updateBagAndRatio,
                            onUpdateZone = { cultivar, area, spreader ->
                                viewModel.updateActiveZoneDetails(cultivar, area, spreader)
                            },
                            onLogApplication = viewModel::logCurrentApplication,
                        )
                    }
                    composable(TurfDestination.ALMANAC.route) {
                        AlmanacScreen(
                            state = state,
                            onSoilTempChange = viewModel::updateSoilTempF,
                            onDeleteApplication = viewModel::deleteApplication,
                            onExportCsv = viewModel::exportCsv,
                            onExportPdf = viewModel::exportBrandedPdf,
                            onOpenDial = {
                                navController.navigate(TurfDestination.DIAL.route) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(TurfDestination.FIELD_KEY.route) {
                        FieldKeyScreen(
                            state = state,
                            onUpdateFilter = viewModel::updateKeyFilter,
                            onLogWeedObservation = viewModel::logWeedObservation,
                            onRunAiScan = viewModel::runAiWeedIdentification,
                            onOpenPaywall = viewModel::openPaywall,
                        )
                    }
                    composable(TurfDestination.SETTINGS.route) {
                        SettingsScreen(
                            state = state,
                            onSelectZone = viewModel::selectZone,
                            onAddZone = viewModel::addZone,
                            onDeleteZone = viewModel::deleteZone,
                            onOpenPaywall = viewModel::openPaywall,
                            onToggleProPreview = viewModel::setProPreviewEnabled,
                            onToggleMetric = viewModel::setUseMetric,
                            onToggleDynamicColor = viewModel::setDynamicColor,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onSignInGoogle = viewModel::signInGoogle,
                            onSignOutGoogle = viewModel::signOutGoogle,
                            onSyncCloudNow = viewModel::syncCloudNow,
                        )
                    }
                }
            }
        }

        if (state.showPaywallSheet) {
            PaywallSheet(
                tier = state.tier,
                offers = state.offers,
                proPreviewEnabled = state.preferences.proPreviewEnabled,
                onSelectOffer = viewModel::launchPurchase,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleProPreview = viewModel::setProPreviewEnabled,
                onDismiss = viewModel::closePaywall,
            )
        }
    }
}

@Composable
private fun AgronomyTopRibbon(
    state: TurfUiState,
    onOpenPaywall: () -> Unit,
) {
    val palette = LocalTurfPalette.current
    val soilDisplay = if (state.preferences.useMetric) {
        "${TurfAgronomyEngine.fahrenheitToCelsius(state.preferences.soilTempF).toInt()}°C"
    } else {
        "${state.preferences.soilTempF.toInt()}°F"
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${state.activeZone.name} · ${state.activeZone.cultivar().displayName} · $soilDisplay",
                    style = TurfMonoStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("txt_top_zone_summary"),
                )
            }
            Surface(
                color = if (state.tier == AppTier.PRO) {
                    palette.harvestBrass
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.small,
                onClick = onOpenPaywall,
                modifier = Modifier.testTag("badge_tier_header"),
            ) {
                Text(
                    text = if (state.tier == AppTier.PRO) {
                        stringResource(R.string.badge_pro)
                    } else {
                        stringResource(R.string.badge_free)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.tier == AppTier.PRO) {
                        palette.onHarvestBrass
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
