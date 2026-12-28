package com.northfield.turflogic.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.turflogic.BuildConfig
import com.northfield.turflogic.TurfLogicApplication
import com.northfield.turflogic.data.ai.WeedAiIdentifier
import com.northfield.turflogic.data.billing.ProOfferUi
import com.northfield.turflogic.data.export.TurfReportExporter
import com.northfield.turflogic.data.local.ApplicationLogEntity
import com.northfield.turflogic.data.local.LawnZoneEntity
import com.northfield.turflogic.data.local.ThemePreference
import com.northfield.turflogic.data.local.TurfDatabase
import com.northfield.turflogic.data.local.TurfPreferences
import com.northfield.turflogic.data.local.WeedLogEntity
import com.northfield.turflogic.data.sync.CloudAccountState
import com.northfield.turflogic.data.sync.CloudSyncRepository
import com.northfield.turflogic.domain.AppTier
import com.northfield.turflogic.domain.ApplicationCategory
import com.northfield.turflogic.domain.AuricleType
import com.northfield.turflogic.domain.GrowthHabit
import com.northfield.turflogic.domain.LiguleType
import com.northfield.turflogic.domain.NpkCalculationInput
import com.northfield.turflogic.domain.NpkCalculationResult
import com.northfield.turflogic.domain.NpkPreset
import com.northfield.turflogic.domain.SeasonalTaskItem
import com.northfield.turflogic.domain.SoilWindowAdvice
import com.northfield.turflogic.domain.SpreaderModel
import com.northfield.turflogic.domain.TurfAgronomyEngine
import com.northfield.turflogic.domain.TurfCatalog
import com.northfield.turflogic.domain.TurfCultivar
import com.northfield.turflogic.domain.VernationType
import com.northfield.turflogic.domain.WeedAiAnalysis
import com.northfield.turflogic.domain.WeedSafetyEvaluation
import com.northfield.turflogic.widget.TurfWindowWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class KeyFilterState(
    val ligule: LiguleType? = null,
    val auricle: AuricleType? = null,
    val vernation: VernationType? = null,
    val habit: GrowthHabit? = null,
    val weedSearchQuery: String = "",
)

data class TurfUiState(
    val isLoading: Boolean = true,
    val zones: List<LawnZoneEntity> = emptyList(),
    val activeZone: LawnZoneEntity = LawnZoneEntity(
        id = TurfDatabase.DEFAULT_ZONE_ID,
        name = "Front Lawn",
    ),
    val applications: List<ApplicationLogEntity> = emptyList(),
    val activeZoneApplications: List<ApplicationLogEntity> = emptyList(),
    val weedLogs: List<WeedLogEntity> = emptyList(),
    val preferences: TurfPreferences = TurfPreferences(),
    val npkResult: NpkCalculationResult = TurfAgronomyEngine.calculateNpkRate(
        NpkCalculationInput(
            areaSqFt = 5000.0,
            nPercent = 24.0,
            pPercent = 0.0,
            kPercent = 6.0,
            bagWeightLbs = 45.0,
            targetNPer1000 = 0.75,
            ytdAppliedNPer1000 = 0.0,
            cultivar = TurfCultivar.TALL_FESCUE,
            spreaderModel = SpreaderModel.SCOTTS_BROADCAST,
        ),
    ),
    val soilAdvice: SoilWindowAdvice = TurfAgronomyEngine.evaluateSoilTempWindow(54.0, TurfCultivar.TALL_FESCUE),
    val seasonalCalendar: List<SeasonalTaskItem> = TurfAgronomyEngine.buildSeasonalCalendar(TurfCultivar.TALL_FESCUE),
    val keyFilter: KeyFilterState = KeyFilterState(),
    val matchedCultivars: List<TurfCultivar> = TurfCultivar.entries,
    val weedEvaluations: List<WeedSafetyEvaluation> = emptyList(),
    val tier: AppTier = AppTier.FREE,
    val offers: List<ProOfferUi> = emptyList(),
    val hasPendingPurchase: Boolean = false,
    val cloudState: CloudAccountState = CloudAccountState(),
    val isAiAnalyzing: Boolean = false,
    val latestAiResult: WeedAiAnalysis? = null,
    val isSyncing: Boolean = false,
    val statusBanner: String? = null,
    val shareExportEvent: Pair<Uri, String>? = null,
    val showPaywallSheet: Boolean = false,
)

class TurfLogicViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as TurfLogicApplication
    private val dao = app.database.turfDao()
    private val prefsRepo = app.preferencesRepository
    private val billingRepo = app.billingRepository
    private val aiIdentifier = WeedAiIdentifier(application)
    private val cloudSyncRepo = CloudSyncRepository(application)
    private val exporter = TurfReportExporter(application)

    private val keyFilterState = MutableStateFlow(KeyFilterState())
    private val aiState = MutableStateFlow<Pair<Boolean, WeedAiAnalysis?>>(false to null)
    private val cloudAccountState = MutableStateFlow(cloudSyncRepo.currentAccountState())
    private val syncBusy = MutableStateFlow(false)
    private val bannerState = MutableStateFlow<String?>(null)
    private val exportUriState = MutableStateFlow<Pair<Uri, String>?>(null)
    private val paywallOpenState = MutableStateFlow(false)

    private val baseDataFlow = combine(
        dao.observeZones(),
        dao.observeAllApplications(),
        dao.observeAllWeedLogs(),
        prefsRepo.preferencesFlow,
    ) { zones, apps, weeds, prefs ->
        BaseDataBundle(zones, apps, weeds, prefs)
    }

    private val auxiliaryFlow = combine(
        keyFilterState,
        billingRepo.offers,
        billingRepo.hasStoreEntitlement,
        billingRepo.hasPendingPurchase,
        billingRepo.statusMessage,
    ) { filter, offers, storeEntitled, pendingPurchase, billingMsg ->
        AuxiliaryBundle(filter, offers, storeEntitled, pendingPurchase, billingMsg)
    }

    private val runtimeFlow = combine(
        aiState,
        cloudAccountState,
        syncBusy,
        bannerState,
        exportUriState,
        paywallOpenState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        RuntimeBundle(
            aiPair = values[0] as Pair<Boolean, WeedAiAnalysis?>,
            cloud = values[1] as CloudAccountState,
            isSyncing = values[2] as Boolean,
            banner = values[3] as String?,
            exportEvent = values[4] as Pair<Uri, String>?,
            paywallOpen = values[5] as Boolean,
        )
    }

    val uiState: StateFlow<TurfUiState> = combine(
        baseDataFlow,
        auxiliaryFlow,
        runtimeFlow,
    ) { base, aux, runtime ->
        val zones = base.zones.ifEmpty {
            listOf(LawnZoneEntity(id = TurfDatabase.DEFAULT_ZONE_ID, name = "Front Lawn"))
        }
        val activeZone = zones.firstOrNull { it.id == base.prefs.activeZoneId } ?: zones.first()
        val cultivar = activeZone.cultivar()
        val zoneApps = base.apps.filter { it.zoneId == activeZone.id }
        val ytdN = zoneApps.sumOf { it.targetNPer1000 }
        val effectiveCapZone = if (activeZone.annualCapOverride != null && activeZone.annualCapOverride > 0.0) {
            activeZone.annualCapOverride
        } else {
            cultivar.annualMaxNPer1000
        }

        val npkCalc = TurfAgronomyEngine.calculateNpkRate(
            NpkCalculationInput(
                areaSqFt = activeZone.areaSqFt,
                nPercent = base.prefs.nPercent,
                pPercent = base.prefs.pPercent,
                kPercent = base.prefs.kPercent,
                bagWeightLbs = base.prefs.bagWeightLbs,
                targetNPer1000 = base.prefs.targetNPer1000,
                ytdAppliedNPer1000 = ytdN,
                cultivar = cultivar,
                spreaderModel = activeZone.spreaderModel(),
            ),
        ).let { result ->
            if (activeZone.annualCapOverride != null && activeZone.annualCapOverride > 0.0) {
                val cap = effectiveCapZone
                result.copy(
                    remainingAnnualNPer1000 = kotlin.math.max(0.0, cap - result.projectedAnnualNPer1000),
                    annualCapFraction = (result.projectedAnnualNPer1000 / cap).toFloat().coerceIn(0f, 1.5f),
                    isCapExceeded = result.projectedAnnualNPer1000 > cap + 0.001,
                    isNearCapWarning = result.projectedAnnualNPer1000 <= cap + 0.001 &&
                        result.projectedAnnualNPer1000 >= cap * 0.85,
                )
            } else {
                result
            }
        }

        val soilAdvice = TurfAgronomyEngine.evaluateSoilTempWindow(base.prefs.soilTempF, cultivar)
        val matchedCultivars = TurfAgronomyEngine.identifyTurfCultivars(
            ligule = aux.filter.ligule,
            auricle = aux.filter.auricle,
            vernation = aux.filter.vernation,
            habit = aux.filter.habit,
        )
        val query = aux.filter.weedSearchQuery.trim().lowercase()
        val filteredWeeds = TurfCatalog.weedDatabase.filter { weed ->
            query.isEmpty() ||
                weed.commonName.lowercase().contains(query) ||
                weed.botanicalName.lowercase().contains(query) ||
                weed.category.lowercase().contains(query)
        }
        val weedEvals = filteredWeeds.map { weed ->
            TurfAgronomyEngine.evaluateWeedSafety(weed, cultivar, base.prefs.soilTempF)
        }
        val tier = if (aux.storeEntitled || (BuildConfig.DEBUG && base.prefs.proPreviewEnabled)) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }

        TurfUiState(
            isLoading = false,
            zones = zones,
            activeZone = activeZone,
            applications = base.apps,
            activeZoneApplications = zoneApps,
            weedLogs = base.weeds,
            preferences = base.prefs,
            npkResult = npkCalc,
            soilAdvice = soilAdvice,
            seasonalCalendar = TurfAgronomyEngine.buildSeasonalCalendar(cultivar),
            keyFilter = aux.filter,
            matchedCultivars = matchedCultivars,
            weedEvaluations = weedEvals,
            tier = tier,
            offers = aux.offers,
            hasPendingPurchase = aux.pendingPurchase,
            cloudState = runtime.cloud,
            isAiAnalyzing = runtime.aiPair.first,
            latestAiResult = runtime.aiPair.second,
            isSyncing = runtime.isSyncing,
            statusBanner = runtime.banner ?: aux.billingMsg,
            shareExportEvent = runtime.exportEvent,
            showPaywallSheet = runtime.paywallOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TurfUiState(),
    )

    init {
        ensureDefaultZone()
    }

    private fun ensureDefaultZone() {
        viewModelScope.launch {
            if (dao.countZones() == 0) {
                dao.upsertZone(
                    LawnZoneEntity(
                        id = TurfDatabase.DEFAULT_ZONE_ID,
                        name = "Front Lawn",
                        cultivarName = TurfCultivar.TALL_FESCUE.name,
                        areaSqFt = 5000.0,
                        spreaderModelName = SpreaderModel.SCOTTS_BROADCAST.name,
                    ),
                )
            }
        }
    }

    fun onResume() {
        billingRepo.refreshPurchases()
        cloudAccountState.value = cloudSyncRepo.currentAccountState()
    }

    fun updateTargetN(value: Double) {
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            prefsRepo.setDialSettings(
                nPercent = prefs.nPercent,
                pPercent = prefs.pPercent,
                kPercent = prefs.kPercent,
                bagWeightLbs = prefs.bagWeightLbs,
                targetNPer1000 = value.coerceIn(0.05, 1.50),
            )
        }
    }

    fun applyNpkPreset(preset: NpkPreset) {
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            prefsRepo.setDialSettings(
                nPercent = preset.nPercent,
                pPercent = preset.pPercent,
                kPercent = preset.kPercent,
                bagWeightLbs = prefs.bagWeightLbs,
                targetNPer1000 = prefs.targetNPer1000,
            )
        }
    }

    fun updateBagAndRatio(nPct: Double, pPct: Double, kPct: Double, bagLbs: Double) {
        val prefs = uiState.value.preferences
        viewModelScope.launch {
            prefsRepo.setDialSettings(
                nPercent = nPct.coerceIn(0.0, 100.0),
                pPercent = pPct.coerceIn(0.0, 100.0),
                kPercent = kPct.coerceIn(0.0, 100.0),
                bagWeightLbs = bagLbs.coerceIn(1.0, 200.0),
                targetNPer1000 = prefs.targetNPer1000,
            )
        }
    }

    fun updateActiveZoneDetails(
        cultivar: TurfCultivar = uiState.value.activeZone.cultivar(),
        areaSqFt: Double = uiState.value.activeZone.areaSqFt,
        spreaderModel: SpreaderModel = uiState.value.activeZone.spreaderModel(),
    ) {
        val current = uiState.value.activeZone
        viewModelScope.launch {
            dao.upsertZone(
                current.copy(
                    cultivarName = cultivar.name,
                    areaSqFt = areaSqFt.coerceIn(100.0, 250000.0),
                    spreaderModelName = spreaderModel.name,
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun updateSoilTempF(tempF: Double) {
        viewModelScope.launch {
            prefsRepo.setSoilTempF(tempF.coerceIn(30.0, 105.0))
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun logCurrentApplication(productName: String, category: ApplicationCategory, notes: String) {
        val state = uiState.value
        val prefs = state.preferences
        val cleanName = productName.trim().ifBlank {
            "${prefs.nPercent.toInt()}-${prefs.pPercent.toInt()}-${prefs.kPercent.toInt()} Turf Feed"
        }
        viewModelScope.launch {
            dao.upsertApplication(
                ApplicationLogEntity(
                    id = UUID.randomUUID().toString(),
                    zoneId = state.activeZone.id,
                    productName = cleanName,
                    nPercent = prefs.nPercent,
                    pPercent = prefs.pPercent,
                    kPercent = prefs.kPercent,
                    targetNPer1000 = if (category == ApplicationCategory.FERTILIZER) prefs.targetNPer1000 else 0.0,
                    productLbsApplied = state.npkResult.totalProductLbs,
                    spreaderSetting = state.npkResult.spreaderSetting,
                    soilTempF = prefs.soilTempF,
                    categoryName = category.name,
                    notes = notes.trim(),
                ),
            )
            bannerState.value = "Logged $cleanName to ${state.activeZone.name}"
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun deleteApplication(id: String) {
        viewModelScope.launch {
            dao.deleteApplication(id)
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun updateKeyFilter(transform: (KeyFilterState) -> KeyFilterState) {
        keyFilterState.value = transform(keyFilterState.value)
    }

    fun logWeedObservation(eval: WeedSafetyEvaluation) {
        val state = uiState.value
        viewModelScope.launch {
            dao.upsertWeedLog(
                WeedLogEntity(
                    id = UUID.randomUUID().toString(),
                    zoneId = state.activeZone.id,
                    weedId = eval.weed.id,
                    weedName = eval.weed.commonName,
                    confidencePct = 100,
                    recommendedActive = eval.recommendedActive,
                    safetyLevelName = eval.safetyLevel.name,
                    notes = eval.safetyReason,
                    isAiScan = false,
                ),
            )
            bannerState.value = "Saved ${eval.weed.commonName} check for ${state.activeZone.name}"
        }
    }

    fun runAiWeedIdentification(photoUri: Uri?) {
        val state = uiState.value
        if (state.tier != AppTier.PRO) {
            paywallOpenState.value = true
            return
        }
        viewModelScope.launch {
            if (photoUri != null) {
                aiState.value = true to aiState.value.second
            }
            val analysis = aiIdentifier.identifyFromUri(
                imageUri = photoUri,
                activeCultivar = state.activeZone.cultivar(),
                soilTempF = state.preferences.soilTempF,
            )
            aiState.value = false to analysis
            runCatching {
                dao.upsertWeedLog(
                    WeedLogEntity(
                        id = UUID.randomUUID().toString(),
                        zoneId = state.activeZone.id,
                        weedId = analysis.identifiedName.lowercase().replace(" ", "_"),
                        weedName = analysis.identifiedName,
                        confidencePct = analysis.confidencePercent,
                        recommendedActive = analysis.safeControlOption,
                        safetyLevelName = analysis.turfSafetyStatus,
                        notes = analysis.diagnosticClues,
                        isAiScan = true,
                    ),
                )
            }
        }
    }

    fun selectZone(zoneId: String) {
        viewModelScope.launch {
            prefsRepo.setActiveZoneId(zoneId)
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun addZone(name: String, cultivar: TurfCultivar, areaSqFt: Double) {
        val state = uiState.value
        if (state.tier != AppTier.PRO && state.zones.size >= 1) {
            paywallOpenState.value = true
            return
        }
        val cleanName = name.trim().ifBlank { "Zone ${state.zones.size + 1}" }
        val newId = UUID.randomUUID().toString()
        viewModelScope.launch {
            dao.upsertZone(
                LawnZoneEntity(
                    id = newId,
                    name = cleanName,
                    cultivarName = cultivar.name,
                    areaSqFt = areaSqFt.coerceIn(100.0, 250000.0),
                    spreaderModelName = state.activeZone.spreaderModelName,
                ),
            )
            prefsRepo.setActiveZoneId(newId)
            bannerState.value = "Added lawn zone: $cleanName"
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun deleteZone(zoneId: String) {
        val state = uiState.value
        if (state.zones.size <= 1) return
        viewModelScope.launch {
            dao.deleteZone(zoneId)
            val fallback = state.zones.firstOrNull { it.id != zoneId }
            if (fallback != null) {
                prefsRepo.setActiveZoneId(fallback.id)
            }
            TurfWindowWidget.refreshAll(getApplication())
        }
    }

    fun exportCsv() {
        val state = uiState.value
        viewModelScope.launch {
            exporter.exportCsvUri(state.zones, state.applications)
                .onSuccess { uri ->
                    exportUriState.value = uri to "text/csv"
                    bannerState.value = "CSV report ready to share"
                }
                .onFailure { bannerState.value = it.message ?: "CSV export failed" }
        }
    }

    fun exportBrandedPdf() {
        val state = uiState.value
        if (state.tier != AppTier.PRO) {
            paywallOpenState.value = true
            return
        }
        viewModelScope.launch {
            exporter.exportPdfUri(
                activeZone = state.activeZone,
                applications = state.activeZoneApplications,
                soilTempF = state.preferences.soilTempF,
            )
                .onSuccess { uri ->
                    exportUriState.value = uri to "application/pdf"
                    bannerState.value = "Branded PDF plan ready"
                }
                .onFailure { bannerState.value = it.message ?: "PDF export failed" }
        }
    }

    fun clearExportEvent() {
        exportUriState.value = null
    }

    fun setUseMetric(enabled: Boolean) = viewModelScope.launch { prefsRepo.setUseMetric(enabled) }

    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }

    fun setThemeMode(mode: ThemePreference) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }

    fun setProPreviewEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setProPreviewEnabled(enabled)
    }

    fun openPaywall() {
        paywallOpenState.value = true
    }

    fun closePaywall() {
        paywallOpenState.value = false
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingRepo.launchPurchaseFlow(activity, productId)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch {
            syncBusy.value = true
            cloudSyncRepo.signInWithGoogle(activity)
                .onSuccess {
                    cloudAccountState.value = it
                    bannerState.value = it.statusText
                }
                .onFailure { err ->
                    bannerState.value = err.message ?: "Google Sign-In unavailable"
                }
            syncBusy.value = false
        }
    }

    fun signOutGoogle() {
        cloudAccountState.value = cloudSyncRepo.signOut()
        bannerState.value = "Signed out of cloud sync"
    }

    fun syncCloudNow() {
        val state = uiState.value
        if (state.tier != AppTier.PRO) {
            paywallOpenState.value = true
            return
        }
        viewModelScope.launch {
            syncBusy.value = true
            cloudSyncRepo.syncSnapshot(
                zones = state.zones,
                applications = state.applications,
                weedLogs = state.weedLogs,
                preferences = state.preferences,
            )
                .onSuccess { msg ->
                    prefsRepo.setLastSyncMs(System.currentTimeMillis())
                    bannerState.value = msg
                }
                .onFailure { err ->
                    bannerState.value = err.message ?: "Cloud sync failed"
                }
            syncBusy.value = false
        }
    }

    fun dismissBanner() {
        bannerState.value = null
        billingRepo.clearStatusMessage()
    }

    private data class BaseDataBundle(
        val zones: List<LawnZoneEntity>,
        val apps: List<ApplicationLogEntity>,
        val weeds: List<WeedLogEntity>,
        val prefs: TurfPreferences,
    )

    private data class AuxiliaryBundle(
        val filter: KeyFilterState,
        val offers: List<ProOfferUi>,
        val storeEntitled: Boolean,
        val pendingPurchase: Boolean,
        val billingMsg: String?,
    )

    private data class RuntimeBundle(
        val aiPair: Pair<Boolean, WeedAiAnalysis?>,
        val cloud: CloudAccountState,
        val isSyncing: Boolean,
        val banner: String?,
        val exportEvent: Pair<Uri, String>?,
        val paywallOpen: Boolean,
    )
}
