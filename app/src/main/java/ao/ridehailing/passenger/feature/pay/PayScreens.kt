package ao.ridehailing.passenger.feature.pay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.phase1.ReferenceFlow
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.feature.ride.ConfirmExit
import ao.ridehailing.passenger.feature.ride.RideNotices
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.AppField
import ao.ridehailing.passenger.core.ui.AppToggle
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FareBox
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.PayRow
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.DangerBg
import ao.ridehailing.passenger.core.ui.theme.DangerInk
import ao.ridehailing.passenger.core.ui.theme.FareMid
import ao.ridehailing.passenger.core.ui.theme.Info
import ao.ridehailing.passenger.core.ui.theme.InfoBg
import ao.ridehailing.passenger.core.ui.theme.InfoInk
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight
import ao.ridehailing.passenger.core.ui.theme.Success
import ao.ridehailing.passenger.core.ui.theme.SuccessBg
import ao.ridehailing.passenger.core.ui.theme.Warning
import ao.ridehailing.passenger.core.ui.theme.WarningBg
import com.stripe.android.Stripe
import com.stripe.android.view.CardInputWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun PayScreen(
    rideId: String,
    amountKz: Long,
    method: String,
    onRate: (String, Long) -> Unit,
    onHome: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onMethods: () -> Unit,
    model: PaymentViewModel = hiltViewModel(),
    sync: ao.ridehailing.passenger.feature.ride.RideSyncViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val paid by sync.payment.collectAsStateWithLifecycle()
    val notice by sync.ride.collectAsStateWithLifecycle()
    val exit = RideNotices.confirmExit(rideId, notice)
    LaunchedEffect(rideId, amountKz, method) { model.start(rideId, amountKz, method, null) }
    LaunchedEffect(paid, notice?.snapshot?.id, notice?.paymentStatus) {
        if (paid == "CONFIRMED" && notice?.snapshot?.id == rideId && notice?.paymentStatus == "CONFIRMED") {
            model.onPaymentEvent("CONFIRMED")
        }
    }
    LaunchedEffect(exit, state.settledByPassenger) {
        if (state.settledByPassenger) return@LaunchedEffect
        when (exit) {
            ConfirmExit.Rate -> onRate(rideId, amountKz)
            ConfirmExit.Leave -> onDismiss()
            ConfirmExit.Stay -> Unit
        }
    }
    LaunchedEffect(state.settledByPassenger) {
        if (state.settledByPassenger) onHome()
    }
    if (exit == ConfirmExit.Leave) return
    if (exit == ConfirmExit.Rate) {
        Column(Modifier.fillMaxSize().background(Card)) {
            ScreenBar("Viagem concluída")
            Text(
                "Pagamento confirmado",
                color = FareMid,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            )
        }
        return
    }
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Chegou ao destino")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            when (state.method) {
                "CARD" -> CardPay(state.amountLabel, state.error, state.needsCvv, { model.chargeCard(!state.needsCvv) }, onMethods)
                "MULTICAIXA" -> MulticaixaPay(state.amountLabel, state.reference, state.paymentStatus, state.link, model::payMulticaixa) { model.switchMethod("CASH") }
                "WALLET" -> WalletPay(state.amountLabel, state.balanceLabel, state.reference, state.paymentStatus, state.error, model::payWallet, model::payMulticaixa)
                else -> CashPay(state.amountKz, state.amountLabel, state.error, model::confirmCash)
            }
            if (state.confirmed) {
                Text("Pagamento confirmado", color = FareMid, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                AppButton("Avaliar motorista", { onRate(rideId, state.amountKz) }, Modifier.padding(top = 12.dp))
            }
        }
    }
}

@Composable
private fun MulticaixaPay(amount: String, reference: String, status: String, link: String?, onPay: () -> Unit, onSwitch: () -> Unit) {
    Box(Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(WarningBg), contentAlignment = Alignment.Center) {
        Text("MX", color = Warning, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    }
    Text("Multicaixa Express", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
    Text(ReferenceFlow.INSTRUCTIONS, color = Ink2, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
    Box(Modifier.padding(vertical = 16.dp)) { FareBox("A pagar", amount.ifBlank { "Kz 0" }, "") }
    if (reference.isNotBlank()) Text(reference, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Text(ReferenceFlow.waiting(status.ifBlank { "PENDING" }), color = Ink3, fontSize = 12.sp)
    link?.let { Text("Também pode pagar na app Multicaixa Express", color = FareMid, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp)) }
    AppButton("Gerar referência", onPay, Modifier.padding(top = 8.dp))
    AppButton("Mudar método de pagamento", onSwitch, Modifier.padding(top = 8.dp), kind = BtnKind.Outline, small = true)
}

@Composable
private fun WalletPay(amount: String, balance: String, reference: String, status: String, error: String?, onPay: () -> Unit, onTopUp: () -> Unit) {
    FareBox("Pagar com a carteira", amount.ifBlank { "Kz 0" }, "Saldo $balance")
    if (reference.isNotBlank()) {
        Text(reference, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        Text(ReferenceFlow.waiting(status.ifBlank { "PENDING" }), color = Ink3, fontSize = 12.sp)
    }
    error?.let { Text(it, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
    AppButton("Pagar $amount", onPay, Modifier.padding(top = 16.dp))
    AppButton("Carregar com Multicaixa", onTopUp, Modifier.padding(top = 8.dp), kind = BtnKind.Outline, small = true)
}

@Composable
private fun CardPay(amount: String, error: String?, needsCvv: Boolean, onPay: () -> Unit, onAdd: () -> Unit) {
    FareBox("Total a pagar", amount.ifBlank { "Kz 0" }, "")
    FieldLabel("Cartão tokenizado")
    Text(
        "O número do cartão fica no banco. Esta app só envia o token.",
        color = InfoInk,
        fontSize = 11.sp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(InfoBg).padding(12.dp),
    )
    if (needsCvv) Text("Para este valor, confirme o CVV na app do banco.", color = Ink2, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    error?.let { Text(it, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
    AppButton("Confirmar e pagar $amount", onPay, Modifier.padding(top = 16.dp))
    AppButton("+ Adicionar novo cartão", onAdd, kind = BtnKind.Ghost, small = true)
}

@Composable
private fun CashPay(amountKz: Long, amount: String, error: String?, onConfirm: () -> Unit) {
    FareBox("Entregar ao motorista", amount.ifBlank { "Kz 0" }, "Dinheiro · Kz exato se possível")
    val tender = 5_000L
    val change = (tender - amountKz).coerceAtLeast(0)
    Column(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(10.dp)).background(Canvas).padding(14.dp)) {
        Text("TROCO A RECEBER", color = Ink3, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("Se pagar com ${KwanzaFormat.format(tender)}", color = Ink2, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(KwanzaFormat.format(change), color = Success, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
    Text(
        "Após entregar o dinheiro, confirme abaixo. O motorista também confirma a receção. Em caso de divergência, a corrida entra em disputa.",
        color = Ink2,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 12.dp),
    )
    error?.let { Text(it, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
    AppButton("Confirmei — entreguei $amount", onConfirm, Modifier.padding(top = 16.dp), kind = BtnKind.Success)
}

@Composable
fun RateScreen(rideId: String, amountKz: Long, onHome: () -> Unit, onReport: () -> Unit, model: RateViewModel = hiltViewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var feedback by remember { mutableStateOf("") }
    LaunchedEffect(rideId) {
        model.bind(rideId)
        if (state.stars == 0) model.setStars(5)
    }
    LaunchedEffect(state.done) { if (state.done) onHome() }
    Column(Modifier.fillMaxSize().background(Card).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("VIAGEM CONCLUÍDA", color = Ink3, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("${KwanzaFormat.format(amountKz)} pagos", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp))
        Box(Modifier.padding(top = 16.dp).size(64.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Primary), contentAlignment = Alignment.Center) {
            Text("J", color = Card, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("Como foi a viagem?", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
        Row(Modifier.padding(vertical = 12.dp)) {
            (1..5).forEach { star ->
                val on = star <= state.stars
                Text(
                    "★",
                    color = if (on) Warning else Ink3,
                    fontSize = 22.sp,
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (on) WarningBg else Canvas)
                        .border(1.5.dp, if (on) Warning else Line, RoundedCornerShape(10.dp))
                        .clickable(remember { MutableInteractionSource() }, null) { model.setStars(star) }
                        .padding(top = 6.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
            Copy.ratingTags.forEach { tag ->
                val on = state.tags.contains(tag)
                Text(
                    tag,
                    color = if (on) Primary else Ink2,
                    fontSize = 11.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier
                        .padding(3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (on) PrimaryLight else Canvas)
                        .border(1.dp, if (on) Primary else Line, RoundedCornerShape(16.dp))
                        .clickable(remember { MutableInteractionSource() }, null) { model.toggleTag(tag) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Text("GORJETA (OPCIONAL)", color = Ink2, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.padding(vertical = 10.dp)) {
            (listOf(0L) + Copy.tipPresets).forEach { tip ->
                val on = state.tipKz == tip
                Text(
                    if (tip == 0L) "Kz 0" else KwanzaFormat.format(tip),
                    color = if (on) Primary else Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (on) PrimaryLight else Canvas)
                        .border(1.5.dp, if (on) Primary else Line, RoundedCornerShape(10.dp))
                        .clickable(remember { MutableInteractionSource() }, null) { model.setTip(tip) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        AppField(feedback, { feedback = it; model.setFeedback(it) }, "Comentário opcional")
        if (state.feedbackError) Text("Máximo 500 caracteres", color = Danger, fontSize = 11.sp)
        AppButton("Submeter avaliação", model::submit, Modifier.padding(top = 16.dp))
        AppButton("Saltar", onHome, kind = BtnKind.Ghost, small = true)
        AppButton("Reportar motorista", onReport, kind = BtnKind.OutlineDanger, small = true)
    }
}

@Composable
fun MethodsScreen(onAddCard: () -> Unit, onBack: () -> Unit, model: PaymentMethodsViewModel = hiltViewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { model.load() }
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Métodos de pagamento", onBack)
        Column(Modifier.padding(16.dp)) {
            FieldLabel("Padrão")
            state.methods.filter { it.defaultMethod }.forEach { method ->
                PayRow(method.label, "Padrão", true, { model.setDefault(method.id) }, method.type.take(1))
            }
            FieldLabel("Outros")
            state.methods.filter { !it.defaultMethod }.forEach { method ->
                PayRow(method.label, if (method.linked) "Ligada" else "Toque para predefinir", false, { model.setDefault(method.id) }, method.type.take(1))
                if (method.type == "CARD") {
                    AppButton("Remover", { model.remove(method.id) }, kind = BtnKind.OutlineDanger, small = true)
                }
            }
            AppButton("Ligar Multicaixa", model::linkMulticaixa, Modifier.padding(top = 8.dp), kind = BtnKind.Outline, small = true)
            AppButton("+ Adicionar cartão", onAddCard, Modifier.padding(top = 8.dp), kind = BtnKind.Outline)
            Text(
                "PCI-DSS  ·  Tokenizado via Stripe. PAN nunca armazenado.",
                color = FareMid,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(SuccessBg).padding(12.dp),
            )
            state.link?.let { Text("Ligação Multicaixa pronta", color = FareMid, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) }
        }
    }
}

@Composable
fun CardScreen(onDone: () -> Unit, model: PaymentMethodsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var widget by remember { mutableStateOf<CardInputWidget?>(null) }
    var save by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Adicionar cartão", onDone)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.5.dp, Info, RoundedCornerShape(12.dp)).padding(14.dp)) {
                Text("NÚMERO DO CARTÃO", color = Ink3, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                CardEntry { widget = it }
            }
            Text(
                "PCI-DSS  ·  Tokenizado via Stripe. PAN nunca sai do dispositivo.",
                color = Ink2,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
            listOf(
                "O número é tokenizado em memória pelo Stripe SDK",
                "Apenas o token é enviado ao backend",
                "CVV nunca armazenado",
                "Pode remover o cartão a qualquer momento",
            ).forEach { note ->
                Text("•  $note", color = Ink3, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(10.dp)).background(Canvas).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AppToggle(save) { save = it }
                Text("Guardar para próximas viagens", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
            }
        }
        AppButton("Adicionar cartão", {
            val current = widget ?: return@AppButton
            val stripe = Stripe(context, BuildConfig.STRIPE_PUBLISHABLE_KEY)
            CoroutineScope(Dispatchers.Main).launch {
                val token = StripeTokenSource(stripe).token(current)
                if (token != null && save) {
                    model.addToken(token)
                    onDone()
                }
            }
        }, Modifier.padding(16.dp))
    }
}
