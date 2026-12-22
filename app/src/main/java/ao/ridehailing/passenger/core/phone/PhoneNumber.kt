package ao.ridehailing.passenger.core.phone

object PhoneNumber {
    fun normalize(raw: String): String? {
        val compact = raw.trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
        if (compact.isEmpty()) return null
        val e164 = if (compact.startsWith("00")) "+${compact.drop(2)}" else compact
        if (!e164.startsWith("+")) return null
        val digits = e164.drop(1)
        if (digits.length !in 8..15) return null
        if (digits.first() == '0') return null
        if (digits.any { !it.isDigit() }) return null
        return "+$digits"
    }

    fun typed(raw: String): String {
        val plus = raw.trim().startsWith("+")
        val digits = raw.filter(Char::isDigit)
        val max = if (!plus && digits.startsWith("00")) 17 else 15
        val kept = digits.take(max)
        return if (plus) "+$kept" else kept
    }
}
