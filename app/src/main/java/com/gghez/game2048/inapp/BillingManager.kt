package com.gghez.game2048.inapp

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*

class BillingManager(
    private val context: Context,
    private val onPurchased: () -> Unit
) {

    private val premiumProducts = listOf(
        "premium_basic",
        "premium_standard",
        "premium_plus",
        "premium_pro",
        "premium_lifetime"
    )

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener { billingResult, purchases ->

            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK &&
                purchases != null
            ) {
                purchases.forEach { purchase ->

                    if (purchase.products.any { it in premiumProducts }) {

                        if (!purchase.isAcknowledged) {
                            val acknowledgePurchaseParams =
                                AcknowledgePurchaseParams.newBuilder()
                                    .setPurchaseToken(purchase.purchaseToken)
                                    .build()

                            billingClient.acknowledgePurchase(
                                acknowledgePurchaseParams
                            ) {
                                savePremium()
                                onPurchased()
                            }
                        } else {
                            savePremium()
                            onPurchased()
                        }
                    }
                }
            }
        }
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun start() {
        billingClient.startConnection(
            object : BillingClientStateListener {

                override fun onBillingSetupFinished(
                    billingResult: BillingResult
                ) {
                    if (billingResult.responseCode ==
                        BillingClient.BillingResponseCode.OK
                    ) {
                        restorePurchases()
                    }
                }

                override fun onBillingServiceDisconnected() {
                }
            }
        )
    }

    fun buy(
        activity: Activity,
        productId: String
    ) {

        val queryProductDetailsParams =
            QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(productId)
                            .setProductType(
                                BillingClient.ProductType.INAPP
                            )
                            .build()
                    )
                )
                .build()

        billingClient.queryProductDetailsAsync(
            queryProductDetailsParams
        ) { billingResult, queryProductDetailsResult ->

            if (billingResult.responseCode !=
                BillingClient.BillingResponseCode.OK
            ) {
                return@queryProductDetailsAsync
            }

            val productDetailsList =
                queryProductDetailsResult.productDetailsList

            if (productDetailsList.isEmpty()) {
                return@queryProductDetailsAsync
            }

            val productDetails = productDetailsList.first()

            val billingFlowParams =
                BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(
                        listOf(
                            BillingFlowParams.ProductDetailsParams
                                .newBuilder()
                                .setProductDetails(productDetails)
                                .build()
                        )
                    )
                    .build()

            billingClient.launchBillingFlow(
                activity,
                billingFlowParams
            )
        }
    }

    private fun restorePurchases() {

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(
            params
        ) { billingResult, purchases ->

            if (billingResult.responseCode ==
                BillingClient.BillingResponseCode.OK
            ) {

                purchases.forEach { purchase ->

                    if (purchase.products.any {
                            it in premiumProducts
                        }
                    ) {
                        savePremium()
                    }
                }
            }
        }
    }

    private fun savePremium() {
        context.getSharedPreferences(
            "app",
            Context.MODE_PRIVATE
        )
            .edit()
            .putBoolean("premium", true)
            .apply()
    }

    fun isPremium(): Boolean {
        return context.getSharedPreferences(
            "app",
            Context.MODE_PRIVATE
        )
            .getBoolean("premium", false)
    }

    fun release() {
        billingClient.endConnection()
    }
}