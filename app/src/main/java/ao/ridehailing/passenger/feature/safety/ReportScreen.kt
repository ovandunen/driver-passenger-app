package ao.ridehailing.passenger.feature.safety

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.AppToggle
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.ScreenBar
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.DangerBg
import ao.ridehailing.passenger.core.ui.theme.DangerInk
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight

@Composable
fun ReportScreen(
    onDone: () -> Unit,
    model: ReportDriverViewModel = hiltViewModel(),
    sync: ao.ridehailing.passenger.feature.ride.RideSyncViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val notice by sync.ride.collectAsStateWithLifecycle()
    val rideId = notice?.snapshot?.id.orEmpty()
    val driverId = notice?.snapshot?.driver?.id.orEmpty()
    var category by remember { mutableStateOf(Copy.reportCategories.first()) }
    var description by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Card)) {
        ScreenBar("Reportar motorista", onDone)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Canvas).padding(12.dp)) {
                Text("João Manuel", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Viagem recente", color = Ink2, fontSize = 11.sp)
            }
            FieldLabel("Motivo")
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Copy.reportCategories.forEach { item ->
                    val on = item == category
                    Text(
                        item,
                        color = if (on) Primary else Ink2,
                        fontSize = 11.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .padding(end = 6.dp, bottom = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) PrimaryLight else Canvas)
                            .border(1.dp, if (on) Primary else Line, RoundedCornerShape(16.dp))
                            .clickable(remember { MutableInteractionSource() }, null) { category = item }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            FieldLabel("Descrição (opcional)")
            BasicTextField(
                value = description,
                onValueChange = { description = it.take(1000) },
                textStyle = TextStyle(color = Ink, fontSize = 13.sp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp).height(80.dp).clip(RoundedCornerShape(12.dp)).border(1.5.dp, Line, RoundedCornerShape(12.dp)).padding(14.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(10.dp)).background(DangerBg).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppToggle(state.blocked) { if (it) model.block(driverId) else model.unblock(driverId) }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Bloquear motorista", color = DangerInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Não voltar a fazer match", color = Ink2, fontSize = 11.sp)
                }
            }
            state.error?.let { Text(it, color = Danger, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) }
            if (state.sent) Text("Reporte enviado", color = Primary, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            AppButton("Submeter reporte", { model.submit(rideId, driverId, category, description) }, Modifier.padding(top = 16.dp), kind = BtnKind.Danger)
            if (state.sent) AppButton("Concluir", onDone, Modifier.padding(top = 8.dp), kind = BtnKind.Outline, small = true)
        }
    }
}
