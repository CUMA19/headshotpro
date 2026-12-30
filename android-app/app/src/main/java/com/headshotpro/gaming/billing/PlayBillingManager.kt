package com.headshotpro.gaming.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*

object BillingSkus {
    const val VIP_PRO_MONTHLY = "vip_pro_monthly"
    const val VIP_PRO_YEARLY = "vip_pro_yearly"
    const val VIP_ULTIMATE_MONTHLY = "vip_ultimate_monthly"
    const val VIP_ULTIMATE_YEARLY = "vip_ultimate_yearly"
    val ALL = listOf(VIP_PRO_MONTHLY, VIP_PRO_YEARLY, VIP_ULTIMATE_MONTHLY, VIP_ULTIMATE_YEARLY)
}

class PlayBillingManager(
    context: Context,
    private val onPurchaseReadyForServerVerification: (productId: String, purchaseToken: String) -> Unit
) : PurchasesUpdatedListener {

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun startConnection(onReady: () -> Unit) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) onReady()
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    fun launchSubscriptionFlow(activity: Activity, productDetails: ProductDetails, offerToken: String) {
        val params = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .setOfferToken(offerToken)
            .build()
        billingClient.launchBillingFlow(
            activity,
            BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(params)).build()
        )
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK || purchases == null) return
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                val productId = purchase.products.firstOrNull() ?: return@forEach
                // Never grant VIP locally before server-side verification succeeds!
                onPurchaseReadyForServerVerification(productId, purchase.purchaseToken)
            }
        }
    }
}
