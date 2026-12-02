package com.linkside.app.ui.payments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.linkside.app.BuildConfig
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

const val STRIPE_RETURN_URL = "linkside://stripe-return"

/**
 * Shared Stripe PaymentSheet presenter. The publishable key is supplied at
 * present-time from the payment-sheet API (not bundled in BuildConfig).
 */
@Composable
fun rememberStripePaymentPresenter(
    onCompleted: () -> Unit,
    onCanceled: () -> Unit,
    onFailed: (String) -> Unit,
    allowsDelayedPaymentMethods: Boolean = false,
): (clientSecret: String, publishableKey: String) -> Unit {
    val context = LocalContext.current.applicationContext
    val paymentSheet = rememberPaymentSheet { result ->
        when (result) {
            is PaymentSheetResult.Completed -> onCompleted()
            is PaymentSheetResult.Canceled -> onCanceled()
            is PaymentSheetResult.Failed ->
                onFailed(result.error.localizedMessage ?: "Payment failed")
        }
    }
    return remember(paymentSheet, allowsDelayedPaymentMethods) {
        { clientSecret, publishableKey ->
            PaymentConfiguration.init(context, publishableKey)
            val googlePay = PaymentSheet.GooglePayConfiguration(
                environment = if (BuildConfig.DEBUG) {
                    PaymentSheet.GooglePayConfiguration.Environment.Test
                } else {
                    PaymentSheet.GooglePayConfiguration.Environment.Production
                },
                countryCode = "US",
                currencyCode = "USD",
            )
            val config = PaymentSheet.Configuration.Builder(merchantDisplayName = "Linkside Golf")
                .googlePay(googlePay)
                .allowsDelayedPaymentMethods(allowsDelayedPaymentMethods)
                .build()
            paymentSheet.presentWithPaymentIntent(clientSecret, config)
        }
    }
}
