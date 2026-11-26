package ao.ridehailing.passenger.feature.call

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import ao.ridehailing.passenger.core.webrtc.VoiceMedia
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.ui.theme.CallMuted
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryDark
import ao.ridehailing.passenger.core.ui.theme.Success
import kotlinx.coroutines.delay

@Composable
fun CallPanel(
    rideId: String,
    phase: RidePhase,
    name: String,
    onClose: () -> Unit,
    incoming: Boolean = false,
    model: CallViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.signallingUrl, state.connected, state.ended) {
        if (state.ended) VoiceMedia.stop()
        else if (state.connected && !state.signallingUrl.isNullOrBlank()) VoiceMedia.open(context, rideId)
    }
    LaunchedEffect(rideId) {
        val start = System.currentTimeMillis()
        if (!incoming) model.start(rideId, phase, start)
        while (true) {
            delay(1000)
            model.tick(System.currentTimeMillis())
        }
    }
    LaunchedEffect(state.ended) { if (state.ended) onClose() }
    val elapsed = rememberElapsed()
    Column(
        Modifier.fillMaxSize().background(Ink).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Primary, PrimaryDark)))
                .padding(3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.take(1).uppercase(), color = Card, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(name, color = Card, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp))
        Text(state.status.ifBlank { "Passageiro · A chamar motorista" }, color = Ink3, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        Text(phaseLine(phase), color = CallMuted, fontSize = 11.sp)
        Text("%02d:%02d".format(elapsed / 60, elapsed % 60), color = Success, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
        Text(
            "Número mascarado · não visível",
            color = Ink3,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 12.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.05f)).padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Row(Modifier.padding(top = 40.dp)) {
            CallKey(if (state.muted) "Som" else "Mudo", 60, Color.White.copy(alpha = 0.1f), model::mute)
            CallKey("Desligar", 72, Danger) { model.end(); onClose() }
            CallKey(if (state.speaker) "Auscult." else "Altif.", 60, Color.White.copy(alpha = 0.1f), model::speaker)
        }
        Text(
            "A chamada é gravada para segurança. O seu número real não é partilhado com o motorista.",
            color = CallMuted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp).widthLimit(),
        )
    }
}

@Composable
private fun CallKey(label: String, size: Int, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 12.dp)) {
        Box(
            Modifier.size(size.dp).clip(CircleShape).background(color).clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(label.take(1), color = Card, fontSize = if (size > 60) 24.sp else 20.sp, fontWeight = FontWeight.Bold)
        }
        Text(label, color = Card, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun rememberElapsed(): Int {
    val start = remember { System.currentTimeMillis() }
    var seconds by remember { androidx.compose.runtime.mutableStateOf(0) }
    LaunchedEffect(start) {
        while (true) {
            delay(1000)
            seconds = ((System.currentTimeMillis() - start) / 1000).toInt()
        }
    }
    return seconds
}

private fun phaseLine(phase: RidePhase) = when (phase) {
    RidePhase.ARRIVED, RidePhase.BOARDING -> "À espera no embarque"
    RidePhase.IN_TRIP -> "Em viagem"
    else -> "A caminho do embarque"
}

private fun Modifier.widthLimit(): Modifier = this.then(Modifier.padding(horizontal = 24.dp))
