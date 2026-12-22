package ao.ridehailing.passenger.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ao.ridehailing.passenger.core.map.PassengerMap
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.ui.DevBanner
import ao.ridehailing.passenger.core.ui.NavTab
import ao.ridehailing.passenger.core.ui.PassengerNav
import ao.ridehailing.passenger.core.ui.theme.Card
import ao.ridehailing.passenger.core.ui.theme.Canvas
import ao.ridehailing.passenger.core.ui.theme.Info
import ao.ridehailing.passenger.core.ui.theme.Ink
import ao.ridehailing.passenger.core.ui.theme.Ink3
import ao.ridehailing.passenger.core.ui.theme.Line
import ao.ridehailing.passenger.core.ui.theme.Success

@Composable
fun HomeScreen(
    onRide: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    onCatalogue: (String) -> Unit = {},
    model: HomeViewModel = hiltViewModel(),
    nearby: NearbyViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val cars by nearby.drivers.collectAsStateWithLifecycle()
    val location = hiltLocation()
    LaunchedEffect(location) {
        while (true) {
            val fix = location.current()
            if (fix != null) model.movePickup(fix.lat, fix.lng)
            kotlinx.coroutines.delay(5_000)
        }
    }
    Column(Modifier.fillMaxSize().background(Canvas)) {
        if (state.devBanner) DevBanner()
        SearchBar(state.query, model::onQuery) { model.submit(onRide) }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
            listOf("ride" to "Corrida", "delivery" to "Entrega", "parcel" to "Encomenda", "marketplace" to "Mercado").forEach { (id, label) ->
                PlaceChip(label) { if (id == "ride") onRide() else onCatalogue(id) }
            }
        }
        if (state.hint.isNotBlank()) {
            Text(state.hint, color = Ink3, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            PassengerMap(state.pickup?.lat ?: -8.8390, state.pickup?.lng ?: 13.2894, "Mapa · Luanda", cars)
            if (state.query.isNotBlank() && state.suggestions.isNotEmpty()) {
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Card),
                ) {
                    state.suggestions.take(5).forEach { place ->
                        RecentRow(place) {
                            model.selectPlace(place)
                            onRide()
                        }
                    }
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            state.saved.forEach { place ->
                PlaceChip(place.label) {
                    model.selectSaved(place.id)
                    onRide()
                }
            }
        }
        Text("RECENTES", color = Ink3, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, bottom = 6.dp))
        val rows = if (state.query.isNotBlank()) state.suggestions else state.recent
        rows.take(5).forEach { place ->
            RecentRow(place) {
                model.selectPlace(place)
                onRide()
            }
        }
        if (rows.isEmpty()) Text(state.pastLabel, color = Ink3, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        PassengerNav(NavTab.Home, onHome = {}, onHistory = onHistory, onProfile = onProfile)
    }
}

@Composable
private fun SearchBar(value: String, onValue: (String) -> Unit, onSubmit: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
            .fillMaxWidth()
            .shadow(2.dp, shape)
            .clip(shape)
            .background(Card)
            .border(1.5.dp, Line, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(16.dp).clip(CircleShape).border(1.5.dp, Ink3, CircleShape))
        BasicTextField(
            value = value,
            onValueChange = onValue,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { onSubmit() },
                onDone = { onSubmit() },
                onGo = { onSubmit() },
                onSend = { onSubmit() },
            ),
            textStyle = TextStyle(color = Ink, fontSize = 14.sp),
            modifier = Modifier
                .padding(start = 10.dp)
                .weight(1f)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                        onSubmit()
                        true
                    } else {
                        false
                    }
                },
            decorationBox = { inner ->
                if (value.isEmpty()) Text("Para onde vai?", color = Ink3, fontSize = 14.sp)
                inner()
            },
        )
        Text(
            "Ir",
            color = Info,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(remember { MutableInteractionSource() }, null, onClick = onSubmit)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun PlaceChip(label: String, onClick: () -> Unit) {
    Text(
        label,
        color = Ink,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .padding(end = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Card)
            .border(1.5.dp, Line, RoundedCornerShape(20.dp))
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun RecentRow(place: Place, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(remember { MutableInteractionSource() }, null, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp).clip(RoundedCornerShape(10.dp)).background(Canvas), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Ink3))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(place.label, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Luanda", color = Ink3, fontSize = 11.sp)
        }
    }
}

@Composable
private fun hiltLocation(): ao.ridehailing.passenger.core.location.LocationFix {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as ao.ridehailing.passenger.PassengerApp
    return dagger.hilt.android.EntryPointAccessors.fromApplication(
        app,
        PassengerHomeEntryPoint::class.java,
    ).location()
}

@dagger.hilt.EntryPoint
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
interface PassengerHomeEntryPoint {
    fun location(): ao.ridehailing.passenger.core.location.LocationFix
}
