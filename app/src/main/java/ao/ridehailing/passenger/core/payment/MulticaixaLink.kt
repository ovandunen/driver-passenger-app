package ao.ridehailing.passenger.core.payment

object MulticaixaLink {
    fun pay(amountKz: Long, merchantId: String, rideId: String): String =
        "multicaixaexpress://pay?amount=$amountKz&merchantId=$merchantId&rideId=$rideId"

    fun link(): String = "multicaixaexpress://link"
}

class ByteShrinker @javax.inject.Inject constructor() : ao.ridehailing.passenger.core.data.ImageCompressor {
    override fun underLimit(bytes: ByteArray): ByteArray {
        val cap = ao.ridehailing.passenger.core.ride.ChatLimits.IMAGE_BYTES
        return if (bytes.size <= cap) bytes else bytes.copyOf(cap)
    }
}
