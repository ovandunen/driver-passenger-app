package ao.ridehailing.passenger.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight
import ao.ridehailing.passenger.core.ui.theme.Success

enum class BtnKind { Primary, Success, Danger, Outline, OutlineDanger, Ghost }

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Primary,
    small: Boolean = false,
    enabled: Boolean = true,
    fill: Boolean = true,
) {
    val shape = RoundedCornerShape(if (small) 10.dp else 14.dp)
    val bg = when (kind) {
        BtnKind.Primary -> Primary
        BtnKind.Success -> Success
        BtnKind.Danger -> Danger
        BtnKind.Outline, BtnKind.OutlineDanger -> Card
        BtnKind.Ghost -> Color.Transparent
    }
    val fg = when (kind) {
        BtnKind.Outline -> Ink
        BtnKind.OutlineDanger -> Danger
        BtnKind.Ghost -> Primary
        else -> Card
    }
    val border = when (kind) {
        BtnKind.Outline -> Line
        BtnKind.OutlineDanger -> Danger
        else -> Color.Transparent
    }
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .height(if (small) 40.dp else 56.dp)
            .graphicsLayer {
                val scale = if (pressed) 0.98f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(shape)
            .background(bg)
            .border(if (border == Color.Transparent) 0.dp else 1.5.dp, border, shape)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }, onTap = { onClick() })
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontSize = if (small) 13.sp else 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text.uppercase(),
        color = Ink2,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
fun AppField(
    value: String,
    onValue: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(Card)
            .border(1.5.dp, if (focused) Primary else Line, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        BasicTextField(
            value = value,
            onValueChange = onValue,
            singleLine = true,
            textStyle = TextStyle(color = Ink, fontSize = 15.sp),
            modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused },
            decorationBox = { inner ->
                if (value.isEmpty()) Text(placeholder, color = Ink3, fontSize = 15.sp)
                inner()
            },
        )
    }
}

@Composable
fun Hint(text: String, error: Boolean = false) {
    Text(text, color = if (error) Danger else Ink3, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
}

@Composable
fun OtpBoxes(code: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(6) { index ->
            val char = code.getOrNull(index)?.toString() ?: ""
            val filled = char.isNotEmpty()
            val active = index == code.length && code.length < 6
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = 40.dp, height = 48.dp)
                    .clip(shape)
                    .background(if (filled) PrimaryLight else Card)
                    .border(if (active) 2.dp else 1.5.dp, if (filled || active) Primary else Line, shape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (filled) char else if (active) "" else "—",
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun AppToggle(on: Boolean, onChange: (Boolean) -> Unit) {
    val knob = if (on) 25.dp else 3.dp
    Box(
        Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(if (on) Success else Ink3)
            .clickable(remember { MutableInteractionSource() }, indication = null) { onChange(!on) },
    ) {
        Box(
            Modifier
                .padding(start = knob, top = 3.dp)
                .size(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Card),
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        color = Ink3,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp,
    )
}
