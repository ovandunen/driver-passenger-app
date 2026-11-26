package ao.ridehailing.passenger.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.phone.AngolanPhone
import ao.ridehailing.passenger.core.ui.AppButton
import ao.ridehailing.passenger.core.ui.BtnKind
import ao.ridehailing.passenger.core.ui.FieldLabel
import ao.ridehailing.passenger.core.ui.Hint
import ao.ridehailing.passenger.core.ui.OtpBoxes
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    onDone: () -> Unit,
    onOnboarding: () -> Unit,
    model: AuthViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    if (state.step == "otp" || state.step == "done" || state.step == "onboarding") {
        OtpScreen(onDone, onOnboarding, model)
        return
    }
    Column(Modifier.fillMaxSize().background(Card).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("BV", color = Primary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 48.dp))
        Text("Boa Viagem", color = Primary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Luanda, Angola", color = Ink3, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 32.dp))
        Column(Modifier.fillMaxWidth()) {
            FieldLabel("Número de telefone")
            Row(
                Modifier.fillMaxWidth().height(52.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(Card).border(1.5.dp, Line, androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🇦🇴  +244", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                Box(Modifier.padding(end = 8.dp).size(width = 1.dp, height = 20.dp).background(Line))
                BasicTextField(
                    value = state.formatted,
                    onValueChange = model::onLocalChanged,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(color = Ink, fontSize = 15.sp),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (state.formatted.isEmpty()) Text("923 456 789", color = Ink3, fontSize = 15.sp)
                        inner()
                    },
                )
            }
            Hint("Apenas números angolanos (+244)")
            state.error?.let { Hint(it, error = true) }
        }
        AppButton("Continuar", model::sendOtp, Modifier.padding(top = 20.dp), enabled = AngolanPhone.valid(state.local))
        Text(
            "Ao continuar, aceita os Termos e a Política de Privacidade",
            color = Ink3,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
fun OtpScreen(onDone: () -> Unit, onOnboarding: () -> Unit, model: AuthViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(1000)
            value = System.currentTimeMillis()
        }
    }
    LaunchedEffect(state.step) {
        if (state.step == "done") onDone()
        if (state.step == "onboarding") onOnboarding()
    }
    val left = ((state.resendAt - now) / 1000).coerceAtLeast(0)
    Column(Modifier.fillMaxSize().background(Card).padding(16.dp)) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Canvas),
            contentAlignment = Alignment.Center,
        ) { Text("‹", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        Text("Introduza o código", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 16.dp))
        Text("Enviámos um código por SMS para", color = Ink2, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        Text(state.phone ?: "+244", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Box(Modifier.padding(vertical = 20.dp)) { OtpBoxes(state.code) }
        BasicTextField(
            value = state.code,
            onValueChange = model::onCodeChanged,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().height(1.dp),
        )
        val clock = "%02d:%02d".format(left / 60, left % 60)
        if (left > 0) {
            Text("Reenviar código em $clock", color = Ink3, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Text(
                "Reenviar código",
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).clickable(remember { MutableInteractionSource() }, null) { model.resend(now) },
            )
        }
        state.error?.let { Hint(it, error = true) }
        val ready = state.code.length == 6
        AppButton(
            if (ready) "Verificar" else "Verificar (${state.code.length}/6)",
            { if (ready) model.onCodeChanged(state.code) },
            Modifier.padding(top = 24.dp),
            enabled = ready,
        )
    }
}

@Composable
fun OnboardingScreen(onDone: () -> Unit, model: OnboardingViewModel = hiltViewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onDone() }
    Column(Modifier.fillMaxSize().background(Card).padding(16.dp)) {
        Text("Bem-vindo!", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("Como se chama?", color = Ink2, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(80.dp)
                .clip(CircleShape)
                .background(PrimaryLight)
                .drawBehind {
                    drawCircle(Primary, style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
                }
                .clickable(remember { MutableInteractionSource() }, null) { model.onPhoto(ByteArray(0)) },
            contentAlignment = Alignment.Center,
        ) { Text("Foto", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        Text("Foto opcional", color = Ink3, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp, bottom = 20.dp))
        FieldLabel("Nome")
        ao.ridehailing.passenger.core.ui.AppField(state.name, model::onName, "O seu nome")
        state.error?.let { Hint(it, error = true) }
        Box(Modifier.weight(1f))
        AppButton("Começar", model::submit)
    }
}
