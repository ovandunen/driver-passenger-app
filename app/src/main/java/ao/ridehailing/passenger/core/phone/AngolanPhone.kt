package ao.ridehailing.passenger.core.phone

object AngolanPhone {
    private val national = Regex("^9\\d{8}$")

    fun localDigits(raw: String): String {
        val digits = raw.filter(Char::isDigit)
        val body = if (digits.startsWith("244")) digits.drop(3) else digits
        return body
    }

    fun valid(local: String): Boolean = national.matches(local)

    fun format(local: String): String = when {
        local.length <= 3 -> local
        local.length <= 6 -> local.substring(0, 3) + " " + local.substring(3)
        else -> local.substring(0, 3) + " " + local.substring(3, 6) + " " + local.substring(6, minOf(9, local.length))
    }

    fun e164(local: String): String? = if (valid(local)) "+244$local" else null
}
