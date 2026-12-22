package ao.ridehailing.passenger.feature.ride

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.ridehailing.passenger.core.map.DashedRoute
import ao.ridehailing.passenger.core.map.MapCar
import ao.ridehailing.passenger.core.map.PassengerMap
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.BottomCard
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FareBox
import ao.ridehailing.passenger.core.ui.PayRow
import ao.ridehailing.passenger.core.ui.PillKind
import ao.ridehailing.passenger.core.ui.PlateBox
import ao.ridehailing.passenger.core.ui.RideHeader
import ao.ridehailing.passenger.core.ui.RouteViz
import ao.ridehailing.passenger.core.ui.SosFab
import ao.ridehailing.passenger.core.ui.StatusPill
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Info
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.Success
import ao.ridehailing.passenger.core.ui.theme.WarnInk
import ao.ridehailing.passenger.core.ui.theme.WarnLine
import ao.ridehailing.passenger.core.ui.theme.Warning
import ao.ridehailing.passenger.core.ui.theme.WarningBg

private fun shownLat(lat: Double, lng: Double, fallback: Double) = if (lat == 0.0 && lng == 0.0) fallback else lat

private fun shownLng(lat: Double, lng: Double, fallback: Double) = if (lat == 0.0 && lng == 0.0) fallback else lng

@Composable
fun ConfirmPhase(
    pickup: String,
    destination: String,
    eta: String,
    quote: String,
    method: String,
    error: String?,
    onMethod: () -> Unit,
    onRequest: () -> Unit,
    lat: Double = -8.8390,
    lng: Double = 13.2894,
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(0.8f)) {
            PassengerMap(shownLat(lat, lng, -8.8390), shownLng(lat, lng, 13.2894), "Rota")
            DashedRoute(Modifier.align(Alignment.Center).size(width = 140.dp, height = 160.dp))
            Box(Modifier.align(Alignment.BottomStart).padding(32.dp).size(14.dp).clip(CircleShape).background(Success).border(3.dp, Card, CircleShape))
            Box(Modifier.align(Alignment.TopEnd).padding(32.dp).size(14.dp).clip(CircleShape).background(Danger).border(3.dp, Card, CircleShape))
        }
        BottomCard {
            RouteViz(pickup.ifBlank { "Recolha" }, destination.ifBlank { "Destino" }, eta)
            Box(Modifier.padding(vertical = 10.dp)) { FareBox("Estimativa", quote.ifBlank { "—" }, "Preço fixo · sem surtos") }
            PayRow(methodTitle(method), methodDesc(method), true, onMethod, methodMark(method))
            error?.let { Text(it, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
            AppButton("Solicitar corrida", onRequest)
        }
    }
}

@Composable
fun SearchingPhase(quote: String, destination: String, onCancel: () -> Unit, lat: Double = -8.8390, lng: Double = 13.2894, cars: List<MapCar> = emptyList()) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            PassengerMap(shownLat(lat, lng, -8.8390), shownLng(lat, lng, 13.2894), "A procurar", cars)
            Radar()
        }
        BottomCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                StatusPill("A procurar motorista", PillKind.Searching)
                Text("A encontrar o seu motorista", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text("Estimativa: $quote", color = Ink2, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                Text(destination, color = Ink2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))
                AppButton("Cancelar (grátis)", onCancel, kind = BtnKind.OutlineDanger, small = true)
            }
        }
    }
}

@Composable
fun AssignedPhase(
    name: String,
    rating: String,
    vehicle: String,
    eta: String,
    arriving: Boolean,
    onChat: () -> Unit,
    onCall: () -> Unit,
    onSos: () -> Unit,
    onCancel: () -> Unit,
    lat: Double = -8.8390,
    lng: Double = 13.2894,
    cars: List<MapCar> = emptyList(),
) {
    val plate = vehicle.substringAfterLast(" · ")
    val car = vehicle.substringBeforeLast(" · ").ifBlank { vehicle }
    Column(Modifier.fillMaxSize()) {
        RideHeader(name.ifBlank { "M" }, "$name $rating".trim(), vehicle, onChat, onCall)
        Box(Modifier.fillMaxWidth().weight(1f)) {
            PassengerMap(shownLat(lat, lng, -8.8390), shownLng(lat, lng, 13.2894), if (arriving) "A 200m · a chegar" else eta.ifBlank { "Motorista a caminho" }, cars)
            Box(Modifier.align(Alignment.TopStart).padding(48.dp).size(22.dp).clip(CircleShape).background(Primary).border(3.dp, Card, CircleShape))
            Box(Modifier.align(Alignment.BottomEnd).padding(48.dp).size(14.dp).clip(CircleShape).background(Success).border(3.dp, Card, CircleShape))
            SosFab(onSos, Modifier.align(Alignment.BottomEnd).padding(16.dp))
        }
        BottomCard {
            if (arriving) {
                StatusPill("A chegar · 200m", PillKind.Arrived)
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ETA", color = Ink3, fontSize = 11.sp)
                        Text(eta.removePrefix("Chega em ").ifBlank { "2 min" }, color = Primary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Reconheça o carro:", color = Ink2, fontSize = 12.sp)
                        Text(car, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CHEGA EM", color = Ink3, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(eta.removePrefix("Chega em ").ifBlank { "—" }, color = Primary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("VIATURA", color = Ink3, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        if (plate.isNotBlank()) PlateBox(plate)
                    }
                }
                AppButton("Cancelar corrida", onCancel, kind = BtnKind.OutlineDanger, small = true)
            }
        }
    }
}

@Composable
fun ArrivedPhase(plate: String, seconds: Int, vehicle: String, onChat: () -> Unit) {
    val clock = "%d:%02d".format(seconds / 60, seconds % 60)
    Column(Modifier.fillMaxSize().background(Card)) {
        Text(
            "O SEU MOTORISTA CHEGOU",
            modifier = Modifier.fillMaxWidth().background(WarningBg).border(width = 1.dp, color = WarnLine).padding(16.dp),
            color = WarnInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Column(Modifier.fillMaxWidth().weight(1f).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
            Box(Modifier.size(72.dp).border(6.dp, Warning, CircleShape), contentAlignment = Alignment.Center) {
                Text(clock, color = Warning, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("janela de embarque", color = Ink3, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            Text("Vá até ao carro", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
            Text("Procure:", color = Ink2, fontSize = 12.sp)
            if (plate.isNotBlank()) PlateBox(plate, large = true)
            Text(vehicle.substringBeforeLast(" · ").ifBlank { vehicle }, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
            Text("Após 5 min sem embarque o motorista pode marcar falta. Não há taxa.", color = Ink3, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 24.dp))
            AppButton("Mensagem ao motorista", onChat, Modifier.padding(top = 16.dp), small = true, fill = false)
        }
    }
}

@Composable
fun InTripPhase(
    name: String,
    rating: String,
    destination: String,
    eta: Int,
    fare: String,
    onChat: () -> Unit,
    onCall: () -> Unit,
    onSos: () -> Unit,
    onShare: () -> Unit,
    lat: Double = -8.8147,
    lng: Double = 13.2302,
    cars: List<MapCar> = emptyList(),
) {
    Column(Modifier.fillMaxSize()) {
        RideHeader(name.ifBlank { "M" }, "Em viagem · $name $rating".trim(), destination, onChat, onCall)
        Box(Modifier.fillMaxWidth().weight(1f)) {
            PassengerMap(shownLat(lat, lng, -8.8147), shownLng(lat, lng, 13.2302), "Rota · em viagem", cars)
            Box(Modifier.align(Alignment.CenterStart).padding(40.dp).size(22.dp).clip(CircleShape).background(Primary).border(3.dp, Card, CircleShape))
            Box(Modifier.align(Alignment.TopEnd).padding(36.dp).size(14.dp).clip(CircleShape).background(Danger).border(3.dp, Card, CircleShape))
            SosFab(onSos, Modifier.align(Alignment.BottomEnd).padding(16.dp))
        }
        BottomCard {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("CHEGADA AO DESTINO", color = Ink3, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("$eta min", color = Primary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Comissão", color = Ink2, fontSize = 12.sp)
                    Text(fare, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                AppButton("Partilhar viagem", onShare, Modifier.weight(1f).padding(end = 5.dp), kind = BtnKind.Outline, small = true, fill = false)
                AppButton("Chat", onChat, Modifier.weight(1f).padding(start = 5.dp), kind = BtnKind.Outline, small = true, fill = false)
            }
        }
    }
}

@Composable
private fun Radar() {
    val pulse by rememberInfiniteTransition(label = "radar").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "scale",
    )
    Box(Modifier.size(120.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(120.dp).border(2.dp, Primary.copy(alpha = 0.15f), CircleShape))
        Box(Modifier.size(80.dp).border(2.dp, Primary.copy(alpha = 0.3f), CircleShape))
        Box(Modifier.size(40.dp).border(2.dp, Primary.copy(alpha = 0.6f), CircleShape))
        Box(Modifier.size(16.dp).clip(CircleShape).background(Primary))
    }
}

internal fun methodTitle(method: String) = when (method) {
    "CARD" -> "Cartão"
    "WALLET" -> "Carteira"
    "MULTICAIXA" -> "Multicaixa Express"
    else -> "Dinheiro"
}

internal fun methodDesc(method: String) = when (method) {
    "CARD" -> "Token do banco. O número não fica na app."
    "WALLET" -> "Saldo da carteira"
    "MULTICAIXA" -> "Referência válida por 30 minutos"
    else -> "Pagar ao motorista no fim"
}

internal fun methodMark(method: String) = when (method) {
    "CARD" -> "C"
    "WALLET" -> "W"
    "MULTICAIXA" -> "M"
    else -> "D"
}
