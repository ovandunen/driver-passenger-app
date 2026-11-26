package ao.ridehailing.passenger.core.ride

import ao.ridehailing.passenger.core.model.RidePhase
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object RideProgress {
    fun follows(current: RidePhase, next: RidePhase): Boolean {
        if (next == RidePhase.CANCELLED || next == RidePhase.NO_SHOW) return true
        return order(next) >= order(current)
    }

    private fun order(phase: RidePhase): Int = when (phase) {
        RidePhase.IDLE -> 0
        RidePhase.REQUESTED -> 1
        RidePhase.MATCHED -> 2
        RidePhase.EN_ROUTE -> 3
        RidePhase.ARRIVED -> 4
        RidePhase.BOARDING -> 5
        RidePhase.IN_TRIP -> 6
        RidePhase.COMPLETED, RidePhase.PAYMENT_DISPUTE -> 7
        RidePhase.RATED -> 8
        RidePhase.CANCELLED, RidePhase.NO_SHOW -> 9
    }
}

object CancelPolicy {
    const val NO_SHOW_KZ = 1_000L
    private const val WINDOW_MS = 5 * 60 * 1000L

    fun visible(phase: RidePhase): Boolean = phase == RidePhase.REQUESTED ||
        phase == RidePhase.MATCHED ||
        phase == RidePhase.EN_ROUTE ||
        phase == RidePhase.ARRIVED

    fun feeKz(phase: RidePhase, arrivedAtMs: Long?, now: Long): Long {
        if (phase != RidePhase.ARRIVED || arrivedAtMs == null) return 0
        return if (now - arrivedAtMs > WINDOW_MS) NO_SHOW_KZ else 0
    }
}

object Proximity {
    fun meters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val radius = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * radius * atan2(sqrt(a), sqrt(1 - a))
    }

    fun arriving(meters: Double): Boolean = meters <= 200.0
}

object ShareLinks {
    fun forRide(rideId: String): String = "https://ride.example.ao/t/$rideId"
}

object CvvPolicy {
    const val THRESHOLD_KZ = 50_000L

    fun needsReentry(amountKz: Long, method: String): Boolean = method == "CARD" && amountKz >= THRESHOLD_KZ
}

object ReferralTerms {
    const val CREDIT_KZ = 500L
    const val EXPIRE_DAYS = 90
}

object ChatLimits {
    const val TEXT = 500
    const val IMAGE_BYTES = 100 * 1024
    const val RETENTION_MS = 24L * 60 * 60 * 1000
}

object CallLimits {
    const val MAX_MS = 30L * 60 * 1000

    fun status(phase: RidePhase): String = when (phase) {
        RidePhase.MATCHED, RidePhase.EN_ROUTE -> "A chamar motorista · A caminho do embarque"
        RidePhase.ARRIVED, RidePhase.BOARDING -> "A chamar motorista · À espera no embarque"
        RidePhase.IN_TRIP -> "A chamar motorista · Em viagem"
        else -> "A chamar motorista"
    }
}

object EmergencyNumbers {
    const val POLICE = "110"
    const val SERVICES = "112"
}
