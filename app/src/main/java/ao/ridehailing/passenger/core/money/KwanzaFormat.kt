package ao.ridehailing.passenger.core.money

import kotlin.math.abs

object KwanzaFormat {
    fun format(amount: Long): String = "Kz ${grouped(amount)}"

    fun grouped(amount: Long): String {
        val digits = abs(amount).toString()
        return digits.reversed().chunked(3).joinToString(".").reversed()
    }

    fun range(minKz: Long, maxKz: Long): String = "${format(minKz)} – ${format(maxKz)}"
}
