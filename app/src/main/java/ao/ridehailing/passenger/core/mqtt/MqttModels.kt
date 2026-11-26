package ao.ridehailing.passenger.core.mqtt

data class MqttMessage(
    val topic: String,
    val body: String,
    val qos: Int,
    val messageId: String = "",
)

data class MqttConfig(
    val host: String,
    val port: Int,
    val tls: Boolean,
    val username: String,
    val password: String,
    val clientId: String,
    val willTopic: String,
    val willBody: String,
    val certPin: String = "",
)
