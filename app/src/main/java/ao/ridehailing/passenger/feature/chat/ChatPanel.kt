package ao.ridehailing.passenger.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryDark
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight
import java.util.Calendar

@Composable
fun ChatPanel(
    rideId: String,
    enabled: Boolean,
    title: String = "",
    plate: String = "",
    onBack: () -> Unit = {},
    model: ChatViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    var draft by remember { mutableStateOf("") }
    LaunchedEffect(rideId, enabled) { model.open(rideId, enabled) }
    Column(Modifier.fillMaxSize().background(Canvas)) {
        Row(
            Modifier.fillMaxWidth().background(PrimaryDark).padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "‹",
                color = Card,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable(remember { MutableInteractionSource() }, null, onClick = onBack)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            )
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text("Motorista · ${title.ifBlank { "Motorista" }}", color = Card, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Número mascarado" + if (plate.isNotBlank() && !plate.contains(" ")) " · $plate" else "",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                )
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.lines.forEach { line ->
                val mine = line.sender.equals("PASSENGER", true)
                val shape = if (mine) {
                    RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                } else {
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
                    Text(
                        line.text.ifBlank { "Imagem" },
                        color = if (mine) Card else Ink,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .clip(shape)
                            .background(if (mine) Primary else Card)
                            .border(if (mine) 0.dp else 1.dp, Line, shape)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                    Text(clock(line.sentAt), color = Ink3, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            quickReplies.forEach { (label, payload) ->
                Text(
                    label,
                    color = Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrimaryLight)
                        .clickable(remember { MutableInteractionSource() }, null) { model.sendQuick(payload) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Card).border(width = 1.dp, color = Line).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(Canvas), contentAlignment = Alignment.Center) {
                Text("+", color = Ink3, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            BasicTextField(
                value = draft,
                onValueChange = { draft = it.take(500) },
                enabled = state.enabled,
                textStyle = TextStyle(color = Ink, fontSize = 13.sp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Canvas)
                    .border(1.5.dp, Line, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    if (draft.isEmpty()) Text("Escrever mensagem...", color = Ink3, fontSize = 13.sp)
                    inner()
                },
            )
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Primary)
                    .clickable(remember { MutableInteractionSource() }, null) {
                        model.sendText(draft)
                        draft = ""
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(">", color = Card, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private val quickReplies = listOf(
    "Onde está?" to Copy.QuickWhere,
    "A descer agora" to Copy.QuickComing,
    "Já cheguei" to Copy.QuickHere,
    "Obrigado!" to Copy.QuickThanks,
)

private fun clock(ms: Long): String {
    if (ms <= 0L) return ""
    val cal = Calendar.getInstance()
    cal.timeInMillis = ms
    return "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}
