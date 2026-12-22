package ao.ridehailing.passenger.feature.ride

import ao.ridehailing.passenger.core.model.DriverCard
import ao.ridehailing.passenger.core.model.Place
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.ride.ShareLinks

data class RideNotice(
    val snapshot: RideSnapshot,
    val paymentStatus: String? = null,
)

enum class ConfirmExit { Stay, Rate, Leave }

object RideNotices {
    fun parse(json: String): RideNotice? {
        val type = value(json, "type") ?: return null
        val rideId = value(json, "rideId") ?: return null
        if (rideId.isBlank()) return null
        if (type == "ride.payment.cash_received") {
            return RideNotice(snapshot(rideId, RidePhase.RATED, json), "CONFIRMED")
        }
        if (type == "ride.payment") {
            val status = value(json, "status")
            val phase = if (status == "CONFIRMED" || status == "PAID") RidePhase.RATED else RidePhase.COMPLETED
            return RideNotice(snapshot(rideId, phase, json), status)
        }
        if (type != "ride.state") return null
        val phase = phaseOf(value(json, "state").orEmpty()) ?: return null
        return RideNotice(snapshot(rideId, phase, json))
    }

    fun promptsPay(phase: RidePhase): Boolean = phase == RidePhase.COMPLETED

    fun reopensPay(current: RideNotice?, next: RideNotice): Boolean {
        if (current == null || current.snapshot.id != next.snapshot.id) return false
        val settled = current.snapshot.phase == RidePhase.RATED ||
            current.paymentStatus == "CONFIRMED" ||
            current.paymentStatus == "PAID"
        return settled && promptsPay(next.snapshot.phase) && next.paymentStatus != "CONFIRMED" && next.paymentStatus != "PAID"
    }

    fun confirmExit(shownRideId: String, notice: RideNotice?): ConfirmExit {
        if (shownRideId.isBlank() || notice == null) return ConfirmExit.Stay
        if (notice.snapshot.id != shownRideId) return ConfirmExit.Leave
        val status = notice.paymentStatus
        if (status == "CONFIRMED" || status == "PAID") return ConfirmExit.Rate
        return when (notice.snapshot.phase) {
            RidePhase.RATED -> ConfirmExit.Rate
            RidePhase.CANCELLED, RidePhase.NO_SHOW -> ConfirmExit.Leave
            else -> ConfirmExit.Stay
        }
    }

    fun rideClosed(phase: RidePhase): Boolean = phase == RidePhase.COMPLETED ||
        phase == RidePhase.PAYMENT_DISPUTE ||
        phase == RidePhase.RATED ||
        phase == RidePhase.CANCELLED ||
        phase == RidePhase.NO_SHOW

    fun phaseOf(wire: String): RidePhase? = when (wire) {
        "requested", "offered" -> RidePhase.REQUESTED
        "accepted", "en_route_to_pickup" -> RidePhase.EN_ROUTE
        "at_pickup" -> RidePhase.ARRIVED
        "passenger_boarded" -> RidePhase.BOARDING
        "en_route_to_destination" -> RidePhase.IN_TRIP
        "at_destination", "payment_pending" -> RidePhase.COMPLETED
        "completed" -> RidePhase.RATED
        "cancelled" -> RidePhase.CANCELLED
        else -> null
    }

    private fun snapshot(rideId: String, phase: RidePhase, json: String): RideSnapshot {
        val method = when (value(json, "paymentMethod") ?: value(json, "method")) {
            "MULTICAIXA", "REFERENCE" -> "MULTICAIXA"
            "CARD", "VISA" -> "CARD"
            else -> "CASH"
        }
        val driver = DriverCard(
            id = value(json, "driverId").orEmpty(),
            name = value(json, "driverName").orEmpty().ifBlank { "Motorista" },
            rating = 4.8,
            make = value(json, "make").orEmpty().ifBlank { "Viatura" },
            model = "",
            color = "",
            plate = value(json, "plate").orEmpty(),
            maskedPhone = "",
            nif = null,
        )
        val fare = value(json, "fareAoa")?.toLongOrNull() ?: value(json, "amountAoa")?.toLongOrNull() ?: 0L
        val eta = value(json, "etaMin")?.toIntOrNull() ?: 0
        return RideSnapshot(
            id = rideId,
            phase = phase,
            pickup = Place("pickup", value(json, "pickupAddress").orEmpty(), coord(json, "pickupLat"), coord(json, "pickupLng")),
            destination = Place("destination", value(json, "destinationAddress").orEmpty(), coord(json, "destLat"), coord(json, "destLng")),
            fareMinKz = fare,
            fareMaxKz = fare,
            etaMin = eta,
            etaMax = eta,
            driver = driver,
            arrivedAtMs = if (phase == RidePhase.ARRIVED) 1L else null,
            paymentMethod = method,
            paymentToken = null,
            noShowFeeKz = 0,
            driverLat = value(json, "driverLat")?.toDoubleOrNull(),
            driverLng = value(json, "driverLng")?.toDoubleOrNull(),
            shareUrl = ShareLinks.forRide(rideId),
        )
    }

    fun number(json: String, name: String) = value(json, name)?.toDoubleOrNull()

    private fun coord(json: String, name: String) = number(json, name) ?: 0.0

    private fun value(json: String, name: String): String? {
        val key = "\"$name\""
        val start = json.indexOf(key)
        if (start < 0) return null
        var index = json.indexOf(':', start + key.length)
        if (index < 0) return null
        index += 1
        while (index < json.length && json[index].isWhitespace()) index += 1
        if (index >= json.length) return null
        if (json[index] == '"') {
            val end = json.indexOf('"', index + 1)
            if (end < 0) return null
            return json.substring(index + 1, end)
        }
        val end = json.indexOfAny(charArrayOf(',', '}'), index)
        if (end < 0) return null
        return json.substring(index, end).trim()
    }
}
