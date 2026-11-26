package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.core.model.DriverCard
import ao.ridehailing.passenger.core.model.FareQuote
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.ProfileState
import ao.ridehailing.passenger.core.model.TripDetail
import ao.ridehailing.passenger.core.ride.Proximity

object PilotData {
    val luanda = Place("pickup", "A minha localização", -8.8390, 13.2894)
    val casa = Place("casa", "Casa", -8.8368, 13.2344)
    val trabalho = Place("trabalho", "Trabalho", -8.8147, 13.2302)
    val aeroporto = Place("aeroporto", "Aeroporto", -8.8584, 13.2312)
    val talatona = Place("talatona", "Talatona", -8.9160, 13.1840)

    fun profile(): ProfileState = ProfileState(
        id = "P-DEV-001",
        name = "Dev Passenger",
        phone = "+244923000111",
        nif = null,
        autoShare = false,
        saved = listOf(casa, trabalho),
        contacts = emptyList(),
        inviteCode = "OLA-ABC123",
    )

    fun driver(): DriverCard = DriverCard(
        id = "D-22",
        name = "João M.",
        rating = 4.8,
        make = "Toyota",
        model = "Corolla",
        color = "Branco",
        plate = "LD-1234-A",
        maskedPhone = "+244 9XX XXX XXX",
        nif = "5412345678",
    )

    fun past(): TripDetail = TripDetail(
        rideId = "R-PAST-1",
        day = "Ontem",
        summary = "Aeroporto → Talatona",
        totalKz = 3_500,
        method = "CASH",
        rating = 5,
        passengerName = "Dev Passenger",
        passengerNif = null,
        pickup = "Aeroporto",
        destination = "Talatona",
        driverName = "João M.",
        driverNif = "5412345678",
        invoiceNumber = "FT 2026/1",
    )

    fun quote(from: Place, to: Place): FareQuote {
        val km = Proximity.meters(from.lat, from.lng, to.lat, to.lng) / 1000.0
        val min = (800 + km * 180).toLong().coerceAtLeast(500)
        return FareQuote(min, min + 600, 12, 15)
    }
}
