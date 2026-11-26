package ao.ridehailing.passenger.core.ride

import ao.ridehailing.passenger.core.model.RidePhase

object RideCodec {
    fun phase(body: String): RidePhase? {
        val raw = quoted(body, "state") ?: return null
        return runCatching { RidePhase.valueOf(raw) }.getOrNull()
    }

    fun eta(body: String): Int? = number(body, "etaMinutes")?.toInt()

    fun arrivedAt(body: String): Long? = number(body, "arrivedAt")

    fun lat(body: String): Double? = number(body, "lat")?.toDouble()

    fun lng(body: String): Double? = number(body, "lng")?.toDouble()

    private fun quoted(body: String, key: String): String? {
        val token = "\"$key\":\""
        val start = body.indexOf(token)
        if (start < 0) return null
        val from = start + token.length
        val end = body.indexOf('"', from)
        return if (end < 0) null else body.substring(from, end)
    }

    private fun number(body: String, key: String): Long? {
        val token = "\"$key\":"
        val start = body.indexOf(token)
        if (start < 0) return null
        val raw = body.substring(start + token.length).trimStart().takeWhile { it.isDigit() || it == '-' }
        return raw.toLongOrNull()
    }
}
