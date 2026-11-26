package ao.ridehailing.passenger.core.mqtt

import ao.ridehailing.passenger.core.storage.TokenStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PassengerOnline @Inject constructor(
    private val manager: MqttConnectionManager,
    private val tokens: TokenStore,
) {
    suspend fun start(rideId: String?): Boolean {
        val id = tokens.passengerId() ?: return false
        val config = manager.brokerConfig(id)
        if (config.host.isBlank() || config.port !in 1..65535) return false
        if (!manager.isReady()) {
            manager.connect(config)
        }
        if (!manager.isReady()) return false
        manager.publish(PassengerTopics.status(id), PresenceBody.online(), MqttQos.AT_LEAST_ONCE)
        PassengerSubscriptions.all(id, rideId).forEach { (topic, qos) ->
            manager.subscribe(topic, qos)
        }
        return true
    }
}
