package ao.ridehailing.passenger.feature.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.AppField
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.phase1.MarketplaceDesk
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MarketplaceViewModel @Inject constructor() : ViewModel() {
    val desk = MarketplaceDesk()
    var rows by mutableStateOf(desk.search("", ""))
        private set
    var notice by mutableStateOf("")
        private set

    fun show(service: String) {
        rows = desk.search("", service)
        notice = service
    }

    fun note(text: String) {
        notice = text
    }
}

@Composable
fun MarketplaceScreen(service: String, onBack: () -> Unit, model: MarketplaceViewModel = hiltViewModel()) {
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    LaunchedEffect(service) { model.show(service) }
    Column(Modifier.fillMaxSize().background(Canvas).verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenBar(title(service), onBack = onBack)
        AppField(query, { query = it }, "Procurar")
        val found = model.desk.search(query, service)
        if (found.isEmpty()) {
            Text("Sem anúncios nesta categoria.", color = Ink3, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        }
        found.forEach { listing ->
            Text("${listing.title} · Kz ${listing.price}", color = Ink, fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp))
            Text(listing.photo, color = Ink3, fontSize = 12.sp)
            AppButton("Pedir", {
                model.desk.open(listing.id, listing.id, "")
                model.show(service)
            })
            Text(model.desk.view("state", listing.id), color = Ink3, fontSize = 12.sp)
            AppButton("Avançar entrega", { model.desk.advance(listing.id); model.show(service) })
        }
        AppField(message, { message = it }, "Mensagem ao vendedor")
        AppButton("Enviar", {
            val kept = model.desk.say(service, "buyer", message)
            model.note(if (kept) "Mensagem enviada" else "A mensagem não foi enviada")
            message = ""
            model.show(service)
        }, Modifier.padding(top = 8.dp))
        Text(model.desk.view("thread", service), color = Ink, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        Text(model.notice, color = Ink3, fontSize = 12.sp)
        AppButton("Avaliar", { model.desk.rate(service, 5, ""); model.show(service) })
        Text("Média ${model.desk.view("average", service)}", color = Ink, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

private fun title(service: String) = when (service) {
    "delivery" -> "Entrega"
    "parcel" -> "Encomenda"
    "marketplace" -> "Mercado"
    else -> "Catálogo"
}
