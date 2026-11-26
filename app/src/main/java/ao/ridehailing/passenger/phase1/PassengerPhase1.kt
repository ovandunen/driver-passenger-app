package ao.ridehailing.passenger.phase1

object CashNotice {
    fun received(type: String, fare: String): String? =
        if (type == "ride.payment.cash_received") fare else null
}

object InvoiceReceipt {
    fun text(status: String): String = if (status == "VALIDATED") "Recibo validado" else "Recibo pendente"
}

object NoShowRules {
    fun text(minutes: Int, metres: Int): String =
        "O motorista espera $minutes min e tem de estar a $metres m do embarque."
}

object ReceiptLink {
    fun url(base: String, rideId: String): String {
        if (base.isBlank() || rideId.isBlank()) return ""
        return base.trimEnd('/') + "/" + rideId
    }
}

object PassengerCalls {
    fun subscription(passengerId: String) = "passengers/$passengerId/subscription"

    fun complaint(rideId: String, driverId: String) =
        """{"type":"NO_CHANGE","rideId":"$rideId","driverId":"$driverId"}"""

    const val CANCEL_WARNING = "Esta anulação conta como uma falta."
}

object PaymentChoice {
    fun allowed(method: String) = method == "CASH" || method == "MULTICAIXA" || method == "CARD" || method == "WALLET"
}

object AddressGeocode {
    fun read(body: String): ao.ridehailing.passenger.core.model.Place? {
        val lat = number(body, "lat") ?: return null
        val lng = number(body, "lng") ?: number(body, "lon") ?: return null
        val label = Regex(""""label"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1)
            ?: Regex(""""display_name"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1)
            ?: return null
        return ao.ridehailing.passenger.core.model.Place("geo", label.substringBefore(","), lat, lng)
    }

    private fun number(body: String, key: String): Double? =
        Regex(""""$key"\s*:\s*"?(-?\d+(?:\.\d+)?)"?""").find(body)?.groupValues?.get(1)?.toDoubleOrNull()
}

object ReferenceFlow {
    fun code(rideId: String, epochMillis: Long) = "$rideId-${epochMillis / 1000}"

    fun waiting(status: String) = when (status) {
        "PAID" -> "Pagamento confirmado"
        "EXPIRED" -> "A referência expirou"
        else -> "A aguardar confirmação do pagamento"
    }

    const val INSTRUCTIONS = "Pague no Multicaixa Express ou num ATM. A referência é válida por 30 minutos."
}

object CardToken {
    fun accepted(token: String) = token.isNotBlank() && !token.matches(Regex("\\d{13,19}"))
}

class WalletBook {
    private var balance = 0L

    fun credit(amount: Long) {
        balance += amount
    }

    fun pay(amount: Long): Boolean {
        if (balance < amount) return false
        balance -= amount
        return true
    }

    fun balance(): Long = balance
}

class MarketplaceDesk {
    private val listings = mutableListOf<Listing>()
    private val chat = mutableMapOf<String, MutableList<String>>()
    private val delivery = mutableMapOf<String, String>()
    private val ratings = mutableMapOf<String, MutableList<Int>>()
    private val disputes = mutableMapOf<String, String>()

    fun services() = listOf("ride", "delivery", "parcel", "marketplace")

    fun add(id: String, sellerId: String, title: String, category: String, photo: String, price: String) {
        listings += Listing(id, sellerId, title, category, photo, price)
    }

    fun search(query: String, category: String): List<Listing> {
        val needle = query.lowercase()
        return listings.filter {
            (category.isBlank() || it.category == category) && (needle.isBlank() || it.title.lowercase().contains(needle))
        }
    }

    fun say(orderId: String, from: String, text: String): Boolean {
        val lower = text.lowercase()
        if (text.isBlank() || lower.contains("phone") || lower.contains("+244") || lower.contains(Regex("""\b9\d{8}\b"""))) {
            return false
        }
        chat.getOrPut(orderId) { mutableListOf() }.add("$from: $text")
        return true
    }

    fun open(orderId: String, listingId: String, driverId: String) {
        delivery[orderId] = if (driverId.isBlank()) "REQUESTED" else "ASSIGNED"
        delivery["$orderId:listing"] = listingId
    }

    fun advance(orderId: String): String {
        val steps = listOf("REQUESTED", "ASSIGNED", "PICKED_UP", "IN_TRANSIT", "DELIVERED")
        val index = steps.indexOf(delivery[orderId])
        if (index < 0 || index == steps.lastIndex) return delivery[orderId] ?: ""
        val next = steps[index + 1]
        delivery[orderId] = next
        return next
    }

    fun rate(merchantId: String, stars: Int, dispute: String) {
        if (stars in 1..5) ratings.getOrPut(merchantId) { mutableListOf() }.add(stars)
        if (dispute.isNotBlank()) disputes[merchantId] = dispute
    }

    fun view(kind: String, id: String): String = when (kind) {
        "thread" -> chat[id].orEmpty().joinToString("\n")
        "state" -> delivery[id].orEmpty()
        "dispute" -> disputes[id].orEmpty()
        else -> {
            val scores = ratings[id].orEmpty()
            if (scores.isEmpty()) "0" else (scores.sum() / scores.size).toString()
        }
    }

    data class Listing(val id: String, val sellerId: String, val title: String, val category: String, val photo: String, val price: String)
}

class VoicePath {
    private var offer = false
    private var answer = false

    fun localOffer(callId: String, from: String, sdp: String): String {
        offer = true
        return """{"type":"call.signal","messageId":"$callId","payload":{"callId":"$callId","from":"$from","sdpType":"offer","sdp":"${sdp.ifBlank { "v=0" }}"}}"""
    }

    fun remote(json: String): Boolean {
        val lower = json.lowercase()
        if (lower.contains("phone") || lower.contains("proxynumber") || lower.contains("+244")) return false
        if (json.contains("\"answer\"")) answer = true
        if (json.contains("\"offer\"")) offer = true
        return true
    }

    fun live(): Boolean = offer && answer
}

object PassengerBlock {
    fun text(blocked: Boolean, until: String): String? =
        if (!blocked) null else if (until.isBlank()) "A conta está bloqueada." else "A conta está bloqueada até $until."
}
