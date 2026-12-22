package ao.ridehailing.passenger.feature.pay

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.PayRepository
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.mqtt.PaymentNotice
import ao.ridehailing.passenger.core.network.NetworkResult
import ao.ridehailing.passenger.core.payment.MulticaixaLink
import ao.ridehailing.passenger.phase1.CardToken
import ao.ridehailing.passenger.phase1.ReferenceFlow
import ao.ridehailing.passenger.phase1.WalletBook
import ao.ridehailing.passenger.core.ride.CancelPolicy
import ao.ridehailing.passenger.core.ride.CvvPolicy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PayUi(
    val amountLabel: String = "",
    val amountKz: Long = 0,
    val method: String = "CASH",
    val link: String? = null,
    val reference: String = "",
    val paymentStatus: String = "",
    val balanceLabel: String = "Kz 0",
    val error: String? = null,
    val confirmed: Boolean = false,
    val settledByPassenger: Boolean = false,
    val needsCvv: Boolean = false,
    val dispute: Boolean = false,
    val noShow: Boolean = false,
)

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val pay: PayRepository,
    private val notice: PaymentNotice,
) : BaseViewModel<PayUi>(PayUi()) {
    private var rideId: String = ""
    private var token: String? = null
    private val wallet = WalletBook()

    fun start(rideId: String, amountKz: Long, method: String, token: String?) {
        this.rideId = rideId
        this.token = token
        setState(
            PayUi(
                amountLabel = KwanzaFormat.format(amountKz),
                amountKz = amountKz,
                method = method,
                needsCvv = CvvPolicy.needsReentry(amountKz, method),
            ),
        )
    }

    fun onNoShow() {
        setState(
            currentState.copy(
                noShow = true,
                amountKz = CancelPolicy.NO_SHOW_KZ,
                amountLabel = KwanzaFormat.format(CancelPolicy.NO_SHOW_KZ),
            ),
        )
    }

    fun payMulticaixa() {
        val walletLoad = currentState.method == "WALLET"
        val code = ReferenceFlow.code(rideId, System.currentTimeMillis())
        val link = MulticaixaLink.pay(currentState.amountKz, "merchant-luanda", rideId)
        setState(
            currentState.copy(
                method = if (walletLoad) "WALLET" else "MULTICAIXA",
                link = link,
                reference = code,
                paymentStatus = "PENDING",
                error = null,
                confirmed = false,
            ),
        )
    }

    fun chargeCard(cvvAccepted: Boolean) {
        if (currentState.needsCvv && !cvvAccepted) return
        val card = token ?: ""
        if (!CardToken.accepted(card)) {
            setState(currentState.copy(error = "O número do cartão não é aceite. Use o token do banco.", confirmed = false))
            return
        }
        viewModelScope.launch {
            when (val result = pay.charge(rideId, card, UUID.randomUUID().toString(), currentState.amountKz)) {
                is NetworkResult.Success -> {
                    setState(currentState.copy(confirmed = true, settledByPassenger = true, error = null, method = "CARD"))
                    notice.paid(rideId, "CARD", currentState.amountKz)
                }
                is NetworkResult.Failure -> setState(currentState.copy(error = Copy.CardDeclined, confirmed = false))
            }
        }
    }

    fun confirmCash() {
        viewModelScope.launch {
            when (val result = pay.confirmCash(rideId, UUID.randomUUID().toString())) {
                is NetworkResult.Success -> {
                    setState(currentState.copy(confirmed = true, settledByPassenger = true, method = "CASH"))
                    notice.paid(rideId, "CASH", currentState.amountKz)
                }
                is NetworkResult.Failure -> setState(currentState.copy(error = result.message))
            }
        }
    }

    fun switchMethod(method: String) {
        setState(currentState.copy(method = method, error = null, needsCvv = CvvPolicy.needsReentry(currentState.amountKz, method)))
    }

    fun payWallet() {
        if (!wallet.pay(currentState.amountKz)) {
            setState(currentState.copy(method = "WALLET", error = "Saldo insuficiente", confirmed = false, balanceLabel = "Kz ${wallet.balance()}"))
            return
        }
        setState(currentState.copy(method = "WALLET", confirmed = true, settledByPassenger = true, error = null, paymentStatus = "PAID", balanceLabel = "Kz ${wallet.balance()}"))
        viewModelScope.launch { notice.paid(rideId, "WALLET", currentState.amountKz) }
    }

    fun onPaymentEvent(status: String) {
        val paid = status == "CONFIRMED"
        if (paid && currentState.method == "WALLET" && currentState.paymentStatus == "PENDING") {
            wallet.credit(currentState.amountKz)
        }
        setState(
            currentState.copy(
                confirmed = paid,
                dispute = status == "PAYMENT_DISPUTE",
                paymentStatus = if (paid) "PAID" else currentState.paymentStatus,
                balanceLabel = "Kz ${wallet.balance()}",
            ),
        )
    }
}
