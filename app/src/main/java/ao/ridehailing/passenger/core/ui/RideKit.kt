package ao.ridehailing.passenger.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Danger
import ao.ridehailing.passenger.core.ui.theme.DangerBg
import ao.ridehailing.passenger.core.ui.theme.DangerInk
import ao.ridehailing.passenger.core.ui.theme.DangerLine
import ao.ridehailing.passenger.core.ui.theme.FareDeep
import ao.ridehailing.passenger.core.ui.theme.FareLeaf
import ao.ridehailing.passenger.core.ui.theme.FareLine
import ao.ridehailing.passenger.core.ui.theme.FareMid
import ao.ridehailing.passenger.core.ui.theme.Info
import ao.ridehailing.passenger.core.ui.theme.InfoBg
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink2
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Primary
import ao.ridehailing.passenger.core.ui.theme.PrimaryDark
import ao.ridehailing.passenger.core.ui.theme.PrimaryLight
import ao.ridehailing.passenger.core.ui.theme.Success
import ao.ridehailing.passenger.core.ui.theme.SuccessBg
import ao.ridehailing.passenger.core.ui.theme.Warning
import ao.ridehailing.passenger.core.ui.theme.WarningBg

enum class PillKind { Online, Searching, InRide, Arrived }

@Composable
fun Avatar(letter: String, size: Int = 38, onDark: Boolean = false) {
    val bg = if (onDark) Color.White.copy(alpha = 0.2f) else Primary
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(letter.take(1).uppercase(), color = Card, fontWeight = FontWeight.Bold, fontSize = if (size >= 64) 22.sp else 13.sp)
    }
}

@Composable
fun StatusPill(text: String, kind: PillKind) {
    val bg = when (kind) {
        PillKind.Online -> SuccessBg
        PillKind.Arrived -> WarningBg
        else -> InfoBg
    }
    val fg = when (kind) {
        PillKind.Online -> FareMid
        PillKind.Arrived -> ao.ridehailing.passenger.core.ui.theme.WarnInk
        else -> ao.ridehailing.passenger.core.ui.theme.InfoInk
    }
    val dot = when (kind) {
        PillKind.Online -> Success
        PillKind.Arrived -> Warning
        else -> Info
    }
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
        Text("  ${text.uppercase()}", color = fg, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BottomCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Card)
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.padding(bottom = 12.dp).size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(Line))
        }
        content()
    }
}

enum class NavTab { Home, History, Profile }

@Composable
fun PassengerNav(tab: NavTab, onHome: () -> Unit, onHistory: () -> Unit, onProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(60.dp).background(Card).border(width = 1.dp, color = Line),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavItem("Início", Icons.Filled.Home, tab == NavTab.Home, onHome)
        NavItem("Histórico", Icons.Filled.DateRange, tab == NavTab.History, onHistory)
        NavItem("Perfil", Icons.Filled.Person, tab == NavTab.Profile, onProfile)
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clickable(remember { MutableInteractionSource() }, null) { onClick() }.padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(if (active) PrimaryLight else Line),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = if (active) Primary else Ink3, modifier = Modifier.size(14.dp))
        }
        Text(label, color = if (active) Primary else Ink3, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun FareBox(label: String, value: String, note: String) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SuccessBg).border(1.5.dp, FareLine, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label.uppercase(), color = FareMid, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Text(value, color = FareDeep, fontSize = if (value.length > 12) 18.sp else 32.sp, fontWeight = if (value.length > 12) FontWeight.Bold else FontWeight.ExtraBold, textAlign = TextAlign.Center)
        if (note.isNotBlank()) Text(note, color = FareLeaf, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun RouteViz(pickup: String, destination: String, meta: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 4.dp, end = 12.dp)) {
            Box(Modifier.size(12.dp).border(3.dp, Success, CircleShape).background(Card, CircleShape))
            Box(Modifier.padding(vertical = 2.dp).size(width = 2.dp, height = 20.dp).background(Line))
            Box(Modifier.size(12.dp).border(3.dp, Danger, CircleShape).background(Card, CircleShape))
        }
        Column(Modifier.weight(1f)) {
            Text("ORIGEM", color = Ink3, fontSize = 10.sp, letterSpacing = 0.3.sp)
            Text(pickup, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("DESTINO", color = Ink3, fontSize = 10.sp, letterSpacing = 0.3.sp, modifier = Modifier.padding(top = 10.dp))
            Text(destination, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (meta.isNotBlank()) Text(meta, color = Ink2, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun RideHeader(letter: String, title: String, subtitle: String, onChat: () -> Unit, onCall: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(PrimaryDark).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(letter, onDark = true)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, color = Card, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        }
        CircleAction(Icons.Filled.Email, Info, onChat)
        Box(Modifier.size(8.dp))
        CircleAction(Icons.Filled.Call, Success, onCall)
    }
}

@Composable
private fun CircleAction(icon: ImageVector, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(color).clickable(remember { MutableInteractionSource() }, null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Card, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun SosFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(52.dp).clip(CircleShape).background(Danger).clickable(remember { MutableInteractionSource() }, null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("SOS", color = Card, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun PlateBox(plate: String, large: Boolean = false) {
    Text(
        plate,
        modifier = Modifier.border(2.dp, Ink, RoundedCornerShape(6.dp)).padding(horizontal = if (large) 18.dp else 12.dp, vertical = if (large) 6.dp else 4.dp),
        color = Ink,
        fontSize = if (large) 24.sp else 18.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
    )
}

@Composable
fun PayRow(title: String, desc: String, selected: Boolean, onClick: () -> Unit, mark: String) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(shape)
            .background(if (selected) PrimaryLight else Card)
            .border(1.5.dp, if (selected) Primary else Line, shape)
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Canvas), contentAlignment = Alignment.Center) {
            Text(mark, color = Primary, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = Ink3, fontSize = 11.sp)
        }
        Box(
            Modifier.size(20.dp).border(2.dp, if (selected) Primary else Line, CircleShape).background(if (selected) Primary else Card, CircleShape).padding(3.dp),
        ) {
            if (selected) Box(Modifier.size(10.dp).align(Alignment.Center).clip(CircleShape).background(Card))
        }
    }
}

@Composable
fun OfflineStrip(text: String) {
    Row(
        Modifier.fillMaxWidth().background(DangerBg).border(width = 1.dp, color = DangerLine).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).border(2.dp, Danger, CircleShape))
        Text(text, color = DangerInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
fun ScreenBar(title: String, onBack: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().height(52.dp).background(Card).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Canvas).clickable(remember { MutableInteractionSource() }, null) { onBack() },
                contentAlignment = Alignment.Center,
            ) { Text("‹", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            textAlign = if (onBack == null) TextAlign.Center else TextAlign.Start,
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        if (onBack != null) Box(Modifier.size(32.dp))
    }
}

@Composable
fun ListRow(title: String, subtitle: String, trailing: String = "›", onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Card)
            .then(if (onClick != null) Modifier.clickable(remember { MutableInteractionSource() }, null) { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotBlank()) Text(subtitle, color = Ink3, fontSize = 11.sp)
        }
        Text(trailing, color = Ink3, fontSize = 14.sp)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
}
