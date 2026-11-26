package ao.ridehailing.passenger.feature.promo

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.AppField
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.ListRow
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryDark

@Composable
fun PromoScreen(onBack: () -> Unit, model: PromotionsViewModel = hiltViewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(Unit) { model.load() }
    val invite = Regex("[A-Z]{2,}-[A-Z0-9]+").find(state.shareText)?.value ?: ""
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Promoções", onBack)
        Column(Modifier.padding(16.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Primary, PrimaryDark)))
                    .padding(16.dp),
            ) {
                Text("CONVIDE AMIGOS", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Ganhe Kz 500 por amigo", color = Card, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text("Na primeira viagem de cada amigo convidado", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Text(
                    invite.ifBlank { "—" },
                    color = Card,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(vertical = 8.dp),
                )
                AppButton("Partilhar código", {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, state.shareText)
                    }
                    context.startActivity(Intent.createChooser(send, "Partilhar código"))
                }, Modifier.padding(top = 12.dp), kind = BtnKind.Outline)
            }
            FieldLabel("Promoções ativas")
            state.grants.forEach { grant ->
                ListRow(grant.code, "Kz ${KwanzaFormat.grouped(grant.remainingKz)} · expira em ${grant.expiresInDays} dias", trailing = KwanzaFormat.format(grant.remainingKz))
            }
            FieldLabel("Tem um código?")
            AppField(code, { code = it }, "OLAPROMO")
            state.error?.let { Text(it, color = ao.ridehailing.passenger.core.ui.theme.Danger, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)) }
            AppButton("Aplicar código", { model.apply(code) }, Modifier.padding(top = 8.dp), small = true)
        }
    }
}
