package ao.ridehailing.passenger.core.mqtt

object MqttUrl {
    fun host(url: String): String = body(url).substringBefore(':')

    fun port(url: String): Int = body(url).substringAfter(':').toInt()

    fun tls(url: String): Boolean = url.startsWith("ssl://")

    private fun body(url: String): String = url.substringAfter("://")
}

object ReconnectDelay {
    fun millis(attempt: Int): Long {
        val shift = attempt.coerceIn(0, 5)
        return (1_000L shl shift).coerceAtMost(30_000L)
    }
}

object MqttQos {
    const val AT_MOST_ONCE = 0
    const val AT_LEAST_ONCE = 1
}

object QosPolicy {
    fun of(topic: String): Int = when {
        topic.endsWith("/location") || topic.endsWith("/chat") || topic.endsWith("/call/quality") -> MqttQos.AT_MOST_ONCE
        else -> MqttQos.AT_LEAST_ONCE
    }
}

object PresenceBody {
    fun online(): String = """{"status":"online"}"""

    fun offline(): String = """{"status":"offline"}"""
}

object MessageIds {
    fun from(body: String): String {
        val key = "\"messageId\":\""
        val start = body.indexOf(key)
        if (start < 0) return ""
        val from = start + key.length
        val end = body.indexOf('"', from)
        return if (end < 0) "" else body.substring(from, end)
    }
}
