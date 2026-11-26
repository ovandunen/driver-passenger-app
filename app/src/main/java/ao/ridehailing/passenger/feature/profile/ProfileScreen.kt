package ao.ridehailing.passenger.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.phone.AngolanPhone
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.AppField
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.ListRow
import ao.ridehailing.passenger.core.ui.NavTab
import ao.ridehailing.passenger.core.ui.PassengerNav
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Primary

@Composable
fun ProfileScreen(
    onMethods: () -> Unit,
    onHistory: () -> Unit,
    onPromo: () -> Unit,
    onLogout: () -> Unit,
    onHome: () -> Unit,
    model: ProfileViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { model.load() }
    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLogout() }
    val profile = state.profile
    Column(Modifier.fillMaxSize().background(Canvas)) {
        ScreenBar("Perfil")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).background(Card)) {
            Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(Primary), contentAlignment = Alignment.Center) {
                    Text(profile?.name?.take(1)?.uppercase() ?: "A", color = Card, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Text(profile?.name ?: "", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Text(displayPhone(profile?.phone), color = Ink3, fontSize = 12.sp)
                AppButton("Editar perfil", { editing = !editing; name = profile?.name.orEmpty() }, Modifier.padding(top = 12.dp), kind = BtnKind.Outline, small = true, fill = false)
            }
            if (editing) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    AppField(name, { name = it }, "O seu nome")
                    AppButton("Guardar", { model.update(name = name); editing = false }, Modifier.padding(vertical = 8.dp), small = true)
                }
            }
            FieldLabel("Lugares guardados")
            profile?.saved?.forEach { ListRow(it.label, "Luanda") }
            Text("+ Adicionar lugar", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp))
            FieldLabel("Contactos de emergência")
            profile?.contacts?.forEach { ListRow(it.name, displayPhone(it.phone)) }
            Text("+ Adicionar contacto · ${profile?.contacts?.size ?: 0} de 3", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp))
            ListRow("Métodos de pagamento", "Cartão · Dinheiro", onClick = onMethods)
            ListRow("Idioma", "Português (Angola)")
            ListRow("Promoções", profile?.inviteCode.orEmpty(), onClick = onPromo)
            ListRow("Histórico", "Recibos", onClick = onHistory)
            Text(
                "Terminar sessão",
                color = Danger,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp).then(Modifier).let { it },
            )
            AppButton("Terminar sessão", model::logout, kind = BtnKind.OutlineDanger, small = true, modifier = Modifier.padding(horizontal = 16.dp))
            Text("Versão ${BuildConfig.VERSION_NAME}", color = Ink3, fontSize = 11.sp, modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally))
        }
        PassengerNav(NavTab.Profile, onHome, onHistory, onProfile = {})
    }
}

private fun displayPhone(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val local = AngolanPhone.format(AngolanPhone.localDigits(raw))
    return if (local.isBlank()) raw else "+244 $local"
}
