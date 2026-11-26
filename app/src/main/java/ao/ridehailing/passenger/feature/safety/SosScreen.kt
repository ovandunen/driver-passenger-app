package ao.ridehailing.passenger.feature.safety

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.ride.EmergencyNumbers
import ao.ridehailing.passenger.core.ui.ListRow
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Ink3

@Composable
fun SosScreen(
    rideId: String,
    driver: String,
    plate: String,
    destination: String,
    onBack: () -> Unit,
    model: SosViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Card)) {
        Column(Modifier.fillMaxWidth().background(Danger).padding(16.dp)) {
            Text(
                "‹  Voltar",
                color = Card,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(remember { MutableInteractionSource() }, null, onClick = onBack),
            )
            Text("EMERGÊNCIA", color = Card.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text("Viagem em curso", color = Card, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text(
                listOf(driver, plate, destination).filter { it.isNotBlank() }.joinToString(" · "),
                color = Card.copy(alpha = 0.85f),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
        ListRow("Partilhar viagem agora", "Enviar link vivo aos contactos de emergência") {
            model.share(rideId, silent = false)
        }
        ListRow("Ligar ${EmergencyNumbers.POLICE}", "Polícia Nacional de Angola") {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${EmergencyNumbers.POLICE}")))
        }
        ListRow("Ligar ${EmergencyNumbers.SERVICES}", "Emergência médica") {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${EmergencyNumbers.SERVICES}")))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .pointerInput(rideId) {
                    detectTapGestures(onLongPress = { model.share(rideId, silent = true) })
                },
        ) {
            ListRow("SOS silencioso", "Partilha localização sem alterar o ecrã (toque longo)")
        }
        if (state.revealed && state.link != null) {
            Text(state.link.orEmpty(), color = Ink3, fontSize = 11.sp, modifier = Modifier.padding(16.dp))
        }
    }
}
