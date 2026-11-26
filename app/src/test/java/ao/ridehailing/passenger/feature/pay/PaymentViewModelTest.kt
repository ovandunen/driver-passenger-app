package ao.ridehailing.passenger.feature.pay

import ao.ridehailing.passenger.MemoryWork
import ao.ridehailing.passenger.core.copy.Copy
import ao.ridehailing.passenger.core.data.FakeWorld
import ao.ridehailing.passenger.core.data.MockHistory
import ao.ridehailing.passenger.core.data.MockPay
import ao.ridehailing.passenger.core.data.MockProfile
import ao.ridehailing.passenger.core.mqtt.PaymentNotice
import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.feature.history.ReceiptDownloadViewModel
import ao.ridehailing.passenger.feature.history.TripHistoryViewModel
import ao.ridehailing.passenger.vmTest
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PaymentViewModelTest {
    @Test
    fun multicaixaBuildsDeepLink() = vmTest {
        val model = pay()
        model.payMulticaixa()
        assertTrue(model.state.value.link!!.startsWith("multicaixaexpress://pay"))
    }

    @Test
    fun cardChargeSucceeds() = vmTest {
        val model = pay(token = "tok_1ABC")
        model.chargeCard(cvvAccepted = true)
        advanceUntilIdle()
        assertTrue(model.state.value.confirmed)
    }

    @Test
    fun cardChargeFailureKeepsMethodSwitch() = vmTest {
        val world = FakeWorld().also { it.cardFails = true }
        val model = PaymentViewModel(MockPay(world), PaymentNotice.None)
        model.start("R-100", 2_500, "CARD", "tok_1ABC")
        model.chargeCard(cvvAccepted = true)
        advanceUntilIdle()
        assertEquals(Copy.CardDeclined, model.state.value.error)
        model.switchMethod("CASH")
        assertEquals("CASH", model.state.value.method)
        assertEquals(null, model.state.value.error)
    }

    @Test
    fun cashConfirm() = vmTest {
        val model = pay()
        model.confirmCash()
        advanceUntilIdle()
        assertTrue(model.state.value.confirmed)
        assertEquals("CASH", model.state.value.method)
    }

    @Test
    fun noShowFeeIsOneThousand() = vmTest {
        val model = pay()
        model.onNoShow()
        assertEquals("Kz 1.000", model.state.value.amountLabel)
        assertTrue(model.state.value.noShow)
    }

    @Test
    fun highValueCardNeedsCvv() = vmTest {
        val model = PaymentViewModel(MockPay(FakeWorld()), PaymentNotice.None)
        model.start("R-100", 50_000, "CARD", "tok_1ABC")
        assertTrue(model.state.value.needsCvv)
        model.chargeCard(cvvAccepted = false)
        advanceUntilIdle()
        assertFalse(model.state.value.confirmed)
    }

    @Test
    fun paymentEventConfirmsOrDisputes() = vmTest {
        val model = pay()
        model.onPaymentEvent("CONFIRMED")
        assertTrue(model.state.value.confirmed)
        model.onPaymentEvent("PAYMENT_DISPUTE")
        assertTrue(model.state.value.dispute)
    }

    private fun pay(token: String? = null): PaymentViewModel {
        val model = PaymentViewModel(MockPay(FakeWorld()), PaymentNotice.None)
        model.start("R-100", 2_500, "CASH", token)
        return model
    }
}

class PaymentMethodsViewModelTest {
    @Test
    fun addRemoveDefaultAndLink() = vmTest {
        val world = FakeWorld()
        val model = PaymentMethodsViewModel(MockPay(world))
        model.load()
        advanceUntilIdle()
        assertTrue(model.state.value.methods.any { it.type == "CASH" })
        model.addToken("tok_1ABC")
        advanceUntilIdle()
        assertTrue(model.state.value.methods.any { it.token == "tok_1ABC" })
        val card = model.state.value.methods.first { it.type == "CARD" }
        model.setDefault(card.id)
        advanceUntilIdle()
        assertTrue(model.state.value.methods.first { it.id == card.id }.defaultMethod)
        model.linkMulticaixa()
        advanceUntilIdle()
        assertTrue(model.state.value.methods.first { it.type == "MULTICAIXA" }.linked)
        assertNotNull(model.state.value.link)
        model.remove(card.id)
        advanceUntilIdle()
        assertTrue(model.state.value.methods.none { it.id == card.id })
    }
}

class TripHistoryViewModelTest {
    @Test
    fun listDetailAndReceiptDownload() = vmTest {
        val world = FakeWorld()
        val model = TripHistoryViewModel(MockHistory(world))
        model.load(HistoryFilter.MONTH)
        advanceUntilIdle()
        assertEquals("R-PAST-1", model.state.value.trips.first().rideId)
        model.open("R-PAST-1")
        advanceUntilIdle()
        assertEquals("Aeroporto", model.state.value.open?.pickup)
        model.download("R-PAST-1")
        advanceUntilIdle()
        assertEquals("R-PAST-1-recibo.pdf", model.state.value.downloadName)
    }
}

class ReceiptDownloadViewModelTest {
    @Test
    fun invoiceWhenNifPresent() = vmTest {
        val world = FakeWorld()
        world.profile = world.profile.copy(nif = "5412345678")
        val work = MemoryWork()
        val model = ReceiptDownloadViewModel(MockHistory(world), MockProfile(world), work)
        model.download("R-PAST-1")
        advanceUntilIdle()
        assertEquals("fatura", model.state.value.kind)
        assertEquals(listOf("R-PAST-1"), work.receipts)
    }

    @Test
    fun simplifiedReceiptWithoutNif() = vmTest {
        val world = FakeWorld()
        val model = ReceiptDownloadViewModel(MockHistory(world), MockProfile(world), MemoryWork())
        model.download("R-PAST-1")
        advanceUntilIdle()
        assertEquals("recibo simplificado", model.state.value.kind)
        assertTrue(model.state.value.bytes > 0)
    }
}
