package ao.ridehailing.passenger.core.mqtt

import ao.ridehailing.passenger.core.model.RideSnapshot

interface RideHail {
    suspend fun announced(snapshot: RideSnapshot): Boolean

    suspend fun cancelled(rideId: String) = Unit

    object None : RideHail {
        override suspend fun announced(snapshot: RideSnapshot) = true
    }
}

interface PaymentNotice {
    suspend fun paid(rideId: String, method: String, amountKz: Long)

    object None : PaymentNotice {
        override suspend fun paid(rideId: String, method: String, amountKz: Long) = Unit
    }
}

internal fun quote(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

fun hailBody(passengerId: String, snapshot: RideSnapshot): String {
    val pickup = snapshot.pickup
    val destination = snapshot.destination
    return """{"type":"ride.request","messageId":${quote(snapshot.id)},"payload":{"rideId":${quote(snapshot.id)},"passengerId":${quote(passengerId)},"paymentMethod":${quote(snapshot.paymentMethod)},"fareAoa":${snapshot.fareMaxKz},"pickup":{"lat":${pickup.lat},"lng":${pickup.lng},"address":${quote(pickup.label)}},"destination":{"lat":${destination.lat},"lng":${destination.lng},"address":${quote(destination.label)}}}}"""
}

fun cancelBody(rideId: String): String =
    """{"type":"ride.state","messageId":${quote("$rideId-cancelled")},"payload":{"rideId":${quote(rideId)},"state":"cancelled","who":"passenger"}}"""

fun paymentBody(
    rideId: String,
    method: String,
    amountKz: Long,
    driverId: String = "",
    passengerId: String = "",
): String {
    val wire = when (method) {
        "MULTICAIXA" -> "REFERENCE"
        "CARD" -> "VISA"
        else -> "CASH"
    }
    return """{"type":"ride.payment","messageId":${quote("$rideId-$wire")},"payload":{"rideId":${quote(rideId)},"status":"CONFIRMED","method":${quote(wire)},"amountAoa":$amountKz,"fare":${quote("$amountKz.00")},"driverId":${quote(driverId)},"passengerId":${quote(passengerId)}}}"""
}
