package ao.ridehailing.passenger.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.core.model.TripDetail
import ao.ridehailing.passenger.core.money.KwanzaFormat
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.NavTab
import ao.ridehailing.passenger.core.ui.PassengerNav
import ao.ridehailing.passenger.core.ui.RouteViz
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.Success

@Composable
fun HistoryScreen(
    onHome: () -> Unit,
    onProfile: () -> Unit,
    history: TripHistoryViewModel = hiltViewModel(),
    receipt: ReceiptDownloadViewModel = hiltViewModel(),
) {
    val state by history.state.collectAsStateWithLifecycle()
    val saved by receipt.state.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(HistoryFilter.WEEK) }
    LaunchedEffect(filter) { history.load(filter) }
    val open = state.open
    if (open != null) {
        TripDetailScreen(open, saved.kind, { history.download(open.rideId); receipt.download(open.rideId) }, history::close)
        return
    }
    Column(Modifier.fillMaxSize().background(Canvas)) {
        ScreenBar("Histórico de viagens")
        Row(Modifier.fillMaxWidth().background(Card)) {
            FilterTab("7 dias", filter == HistoryFilter.WEEK) { filter = HistoryFilter.WEEK }
            FilterTab("30 dias", filter == HistoryFilter.MONTH) { filter = HistoryFilter.MONTH }
            FilterTab("Este ano", filter == HistoryFilter.YEAR) { filter = HistoryFilter.YEAR }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (state.trips.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sem viagens ainda", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("As corridas concluídas aparecem aqui.", color = Ink3, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
            state.trips.forEach { trip -> TripCard(trip) { history.open(trip.rideId) } }
        }
        PassengerNav(NavTab.History, onHome, {}, onProfile)
    }
}

@Composable
private fun RowScope.FilterTab(label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.weight(1f).clickable(remember { MutableInteractionSource() }, null, onClick = onClick).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = if (active) Primary else Ink3, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(2.dp).background(if (active) Primary else Card))
    }
}

@Composable
private fun TripCard(trip: TripDetail, onOpen: () -> Unit) {
    val parts = trip.summary.split("→").map { it.trim() }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(Card)
            .border(1.dp, Line, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text(trip.day, color = Ink3, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(KwanzaFormat.format(trip.totalKz), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Row {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 8.dp, top = 3.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Success))
                Box(Modifier.padding(vertical = 2.dp).size(width = 2.dp, height = 14.dp).background(Line))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Danger))
            }
            Column(Modifier.weight(1f)) {
                Text(parts.getOrElse(0) { trip.pickup }, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text(parts.getOrElse(1) { trip.destination }, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("${trip.driverName} ★ ${trip.rating} · ${methodLabel(trip.method)}", color = Ink3, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("Recibo", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(remember { MutableInteractionSource() }, null, onClick = onOpen))
        }
    }
}

@Composable
private fun TripDetailScreen(trip: TripDetail, kind: String, onDownload: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Detalhe da viagem", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(16.dp)) {
                Text(trip.day, color = Ink3, fontSize = 11.sp)
                RouteViz(trip.pickup, trip.destination, "")
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Column(Modifier.padding(16.dp)) {
                FieldLabel("Motorista")
                Text("${trip.driverName}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Column(Modifier.padding(16.dp)) {
                FieldLabel("Recibo")
                ReceiptLine("Total", KwanzaFormat.format(trip.totalKz), bold = true)
                Text("NIF ${mask(trip.driverNif ?: trip.passengerNif)} · ${trip.invoiceNumber}", color = Ink3, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                Text("Pago: ${methodLabel(trip.method)}", color = Ink2, fontSize = 12.sp)
                if (kind.isNotBlank()) Text(kind, color = Primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
            }
            AppButton("Descarregar recibo (PDF)", onDownload, Modifier.padding(16.dp), kind = BtnKind.Outline)
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String, bold: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = if (bold) Ink else Ink2, fontSize = if (bold) 16.sp else 13.sp, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Normal, modifier = Modifier.weight(1f))
        Text(value, color = Ink, fontSize = if (bold) 16.sp else 13.sp, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}

private fun methodLabel(method: String) = when (method) {
    "CARD" -> "Cartão"
    "MULTICAIXA" -> "Multicaixa"
    else -> "Dinheiro"
}

private fun mask(nif: String?): String {
    if (nif.isNullOrBlank() || nif.length < 7) return "—"
    return nif.take(4) + "..." + nif.takeLast(3)
}
