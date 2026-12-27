package com.northfield.turflogic.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ProProductIds {
    const val MONTHLY = "turflogic_pro_monthly"
    const val YEARLY = "turflogic_pro_yearly"
    const val LIFETIME = "turflogic_pro_lifetime"
}

data class ProOfferUi(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val periodLabel: String,
    val isBestValue: Boolean = false,
    val isInApp: Boolean = false,
)

class PlayBillingRepository(
    context: Context,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val appContext = context.applicationContext

    private val defaultOffers = listOf(
        ProOfferUi(
            productId = ProProductIds.YEARLY,
            title = "Annual Pro",
            formattedPrice = "$24.99",
            periodLabel = "/yr",
            isBestValue = true,
            isInApp = false,
        ),
        ProOfferUi(
            productId = ProProductIds.MONTHLY,
            title = "Monthly Pro",
            formattedPrice = "$3.99",
            periodLabel = "/mo",
            isBestValue = false,
            isInApp = false,
        ),
        ProOfferUi(
            productId = ProProductIds.LIFETIME,
            title = "Lifetime Unlock",
            formattedPrice = "$49.99",
            periodLabel = "once",
            isBestValue = false,
            isInApp = true,
        ),
    )

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var subsEntitled = false
    private var inAppEntitled = false

    private val _offers = MutableStateFlow(defaultOffers)
    val offers: StateFlow<List<ProOfferUi>> = _offers.asStateFlow()

    private val _hasStoreEntitlement = MutableStateFlow(false)
    val hasStoreEntitlement: StateFlow<Boolean> = _hasStoreEntitlement.asStateFlow()

    private val _hasPendingPurchase = MutableStateFlow(false)
    val hasPendingPurchase: StateFlow<Boolean> = _hasPendingPurchase.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var billingClient: BillingClient? = null

    fun initialize() {
        if (billingClient != null) return
        runCatching {
            val pendingParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
            val client = BillingClient.newBuilder(appContext)
                .setListener(this)
                .enablePendingPurchases(pendingParams)
                .enableAutoServiceReconnection()
                .build()
            billingClient = client
            connectAndQuery(client)
        }
    }

    private fun connectAndQuery(client: BillingClient) {
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        queryAllProductDetails(client)
                        refreshPurchases()
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Auto service reconnection handles transient drops in Billing v8.
                }
            },
        )
    }

    fun refreshPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) {
            connectAndQuery(client)
            return
        }
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                subsEntitled = handlePurchasesList(client, purchases)
                updateCombinedEntitlement(purchases)
            }
        }
        client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                inAppEntitled = handlePurchasesList(client, purchases)
                updateCombinedEntitlement(purchases)
            }
        }
    }

    fun restorePurchases() {
        _statusMessage.value = "Checking Google Play purchases..."
        refreshPurchases()
    }

    fun launchPurchaseFlow(activity: Activity, productId: String): Boolean {
        val client = billingClient
        val details = productDetailsMap[productId]
        val offerToken = if (details?.productType == BillingClient.ProductType.SUBS) {
            details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            null
        }
        val launched = when {
            client == null || !client.isReady || details == null -> {
                _statusMessage.value = "Google Play Billing unavailable offline. Use Test Pro Preview in Settings."
                false
            }
            details.productType == BillingClient.ProductType.SUBS && offerToken.isNullOrBlank() -> {
                _statusMessage.value = "No active subscription offer found."
                false
            }
            else -> {
                val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .apply { if (!offerToken.isNullOrBlank()) setOfferToken(offerToken) }
                    .build()
                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productParams))
                    .build()
                val result = client.launchBillingFlow(activity, flowParams)
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    _statusMessage.value = result.debugMessage.ifBlank { "Unable to launch checkout." }
                    false
                } else {
                    true
                }
            }
        }
        return launched
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        val client = billingClient ?: return
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    val active = handlePurchasesList(client, purchases)
                    if (active) {
                        _hasStoreEntitlement.value = true
                        _statusMessage.value = "TurfLogic Pro unlocked."
                    }
                    refreshPurchases()
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _statusMessage.value = "Purchase canceled."
            }
            else -> {
                val msg = billingResult.debugMessage.ifBlank {
                    "Billing error ${billingResult.responseCode}"
                }
                _statusMessage.value = msg
            }
        }
    }

    private fun queryAllProductDetails(client: BillingClient) {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()
        client.queryProductDetailsAsync(subsParams) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                publishOffers()
            }
        }

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(ProProductIds.LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()
        client.queryProductDetailsAsync(inAppParams) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                publishOffers()
            }
        }
    }

    private fun publishOffers() {
        _offers.value = defaultOffers.map { fallback ->
            val live = productDetailsMap[fallback.productId] ?: return@map fallback
            val livePrice = if (live.productType == BillingClient.ProductType.SUBS) {
                live.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                live.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (livePrice.isNullOrBlank()) fallback else fallback.copy(formattedPrice = livePrice)
        }
    }

    private fun handlePurchasesList(client: BillingClient, purchases: List<Purchase>): Boolean {
        var entitled = false
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                entitled = true
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    scope.launch {
                        client.acknowledgePurchase(ackParams) { }
                    }
                }
            }
        }
        return entitled
    }

    private fun updateCombinedEntitlement(latestBatch: List<Purchase>) {
        _hasPendingPurchase.value = latestBatch.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        _hasStoreEntitlement.value = subsEntitled || inAppEntitled
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
