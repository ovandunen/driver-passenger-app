package ao.ridehailing.passenger.feature.pay

import android.view.ContextThemeWrapper
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.stripe.android.PaymentConfiguration
import com.stripe.android.Stripe
import com.stripe.android.view.CardInputWidget
import ao.ridehailing.passenger.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CardEntry(onWidget: (CardInputWidget) -> Unit) {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            val themed = ContextThemeWrapper(context, android.R.style.Theme_Material_Light)
            if (BuildConfig.STRIPE_PUBLISHABLE_KEY.startsWith("pk_")) {
                runCatching { PaymentConfiguration.init(context, BuildConfig.STRIPE_PUBLISHABLE_KEY) }
            }
            CardInputWidget(themed).also(onWidget)
        },
    )
}

class StripeTokenSource(private val stripe: Stripe) {
    suspend fun token(widget: CardInputWidget): String? = withContext(Dispatchers.IO) {
        val params = widget.cardParams ?: return@withContext null
        runCatching { stripe.createCardTokenSynchronous(params).id }.getOrNull()
    }
}
