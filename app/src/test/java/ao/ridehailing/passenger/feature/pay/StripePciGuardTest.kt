package ao.ridehailing.passenger.feature.pay

import ao.ridehailing.passenger.core.network.AddCardRequest
import ao.ridehailing.passenger.core.network.ChargeRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class StripePciGuardTest {
    @Test
    fun cardBodiesDoNotContainPan() {
        val add = AddCardRequest(type = "CARD", stripeToken = "tok_1ABC")
        val charge = ChargeRequest(stripeToken = "tok_1ABC", clientRequestId = "req-1")
        val body = """{"type":"${add.type}","stripeToken":"${add.stripeToken}"}{"stripeToken":"${charge.stripeToken}","clientRequestId":"${charge.clientRequestId}"}"""
        assertFalse(Regex("\\b\\d{13,16}\\b").containsMatchIn(body))
        assertFalse(body.contains("cvv", ignoreCase = true))
        assertFalse(body.contains("cardNumber"))
        val addFields = AddCardRequest::class.java.declaredFields.map { it.name }.filter { fieldName(it) }.toSet()
        assertEquals(setOf("type", "stripeToken"), addFields)
        val chargeFields = ChargeRequest::class.java.declaredFields.map { it.name }.filter { fieldName(it) }.toSet()
        assertEquals(setOf("stripeToken", "clientRequestId"), chargeFields)
    }

    private fun fieldName(name: String): Boolean = name != "Companion" && !name.startsWith('$')
}
