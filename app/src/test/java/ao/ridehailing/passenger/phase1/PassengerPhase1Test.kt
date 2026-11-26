package ao.ridehailing.passenger.phase1

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PassengerPhase1Test {
    @Test
    fun thePassengerSeesTheCashFareWhenTheDriverConfirmsIt() {
        assertEquals("13850.00", CashNotice.received("ride.payment.cash_received", "13850.00"))
        assertNull(CashNotice.received("ride.state", "13850.00"))
    }

    @Test
    fun theReceiptFollowsTheFakeInvoiceJob() {
        assertEquals("Recibo pendente", InvoiceReceipt.text("PENDING_SUBMISSION"))
        assertEquals("Recibo validado", InvoiceReceipt.text("VALIDATED"))
    }

    @Test
    fun noShowRulesComeFromTheServerMinutesAndMetres() {
        assertEquals("O motorista espera 5 min e tem de estar a 100 m do embarque.", NoShowRules.text(5, 100))
    }

    @Test
    fun aBlockedPassengerSeesTheBlockEnd() {
        assertNull(PassengerBlock.text(false, ""))
        assertEquals("A conta está bloqueada até 2026-11-26T12:00:00Z.",
            PassengerBlock.text(true, "2026-11-26T12:00:00Z"))
    }

    @Test
    fun theReceiptAddressComesFromTheConfiguredBase() {
        assertEquals("http://localhost:8083/R1", ReceiptLink.url("http://localhost:8083", "R1"))
        assertEquals("", ReceiptLink.url("", "R1"))
    }

    @Test
    fun cashMulticaixaCardAndWalletArePaymentChoices() {
        assertTrue(PaymentChoice.allowed("CASH"))
        assertTrue(PaymentChoice.allowed("MULTICAIXA"))
        assertTrue(PaymentChoice.allowed("CARD"))
        assertTrue(PaymentChoice.allowed("WALLET"))
        assertFalse(PaymentChoice.allowed("NFC"))
    }

    @Test
    fun subscriptionComplaintAndCancelWarningUseTheExistingContract() {
        assertEquals("passengers/P1/subscription", PassengerCalls.subscription("P1"))
        assertTrue(PassengerCalls.complaint("R1", "D1").contains("NO_CHANGE"))
        assertTrue(PassengerCalls.CANCEL_WARNING.contains("falta"))
    }

    @Test
    fun anAddressFromTheBackendBecomesAPlace() {
        val place = AddressGeocode.read("""{"label":"Maianga, Luanda","lat":1.25,"lng":2.5}""")
        assertEquals("Maianga", place?.label)
        assertEquals(1.25, place?.lat)
        assertEquals(2.5, place?.lng)
        assertNull(AddressGeocode.read("{}"))
    }

    @Test
    fun aMulticaixaReferenceWaitsForConfirmationAndTheWalletRejectsAShortBalance() {
        assertEquals("R1-100", ReferenceFlow.code("R1", 100_000))
        assertEquals("A aguardar confirmação do pagamento", ReferenceFlow.waiting("PENDING"))
        assertEquals("Pagamento confirmado", ReferenceFlow.waiting("PAID"))
        assertTrue(ReferenceFlow.INSTRUCTIONS.contains("30 minutos"))
        assertFalse(CardToken.accepted("4242424242424242"))
        assertTrue(CardToken.accepted("tok_test"))
        val wallet = WalletBook()
        assertFalse(wallet.pay(1000))
        wallet.credit(2500)
        assertTrue(wallet.pay(1000))
        assertEquals(1500L, wallet.balance())
    }

    @Test
    fun catalogueChatDeliveryAndRatingStayMasked() {
        val desk = MarketplaceDesk()
        assertEquals(listOf("ride", "delivery", "parcel", "marketplace"), desk.services())
        desk.add("L1", "S1", "Envelope", "parcel", "envelope", "1500.00")
        assertEquals("L1", desk.search("env", "parcel").first().id)
        assertFalse(desk.say("O1", "buyer", "liga +244923000111"))
        assertTrue(desk.say("O1", "buyer", "Estou no portão"))
        assertFalse(desk.view("thread", "O1").contains("+244"))
        desk.open("O1", "L1", "D1")
        assertEquals("ASSIGNED", desk.view("state", "O1"))
        assertEquals("PICKED_UP", desk.advance("O1"))
        desk.rate("S1", 4, "Atraso na entrega")
        assertEquals("4", desk.view("average", "S1"))
        assertEquals("Atraso na entrega", desk.view("dispute", "S1"))
    }

    @Test
    fun anOfferAndAnswerOpenTheVoicePath() {
        val voice = VoicePath()
        val offer = voice.localOffer("R-1", "passenger", "v=0")
        assertTrue(offer.contains("\"from\":\"passenger\""))
        assertFalse(offer.contains("phone"))
        assertFalse(voice.remote("""{"sdpType":"answer","phone":"+244923000111"}"""))
        assertFalse(voice.live())
        assertTrue(voice.remote("""{"sdpType":"answer","sdp":"v=0"}"""))
        assertTrue(voice.live())
    }
}
