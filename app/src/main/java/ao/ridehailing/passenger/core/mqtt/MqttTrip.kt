package ao.ridehailing.passenger.core.mqtt

import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.storage.TokenStore
import ao.ridehailing.passenger.feature.ride.RideSync
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MqttRideHail @Inject constructor(
    private val mqtt: MqttConnectionManager,
    private val online: PassengerOnline,
    private val tokens: TokenStore,
) : RideHail {
    override suspend fun announced(snapshot: RideSnapshot): Boolean {
        val passengerId = tokens.passengerId() ?: return false
        if (!online.start(snapshot.id)) return false
        val body = hailBody(passengerId, snapshot)
        val own = mqtt.publish(PassengerTopics.rideRequest(passengerId), body, MqttQos.AT_LEAST_ONCE)
        val city = mqtt.publish(PassengerTopics.cityRideRequests(), body, MqttQos.AT_LEAST_ONCE)
        return own || city
    }

    override suspend fun cancelled(rideId: String) {
        if (rideId.isBlank()) return
        mqtt.publish(PassengerTopics.state(rideId), cancelBody(rideId), MqttQos.AT_LEAST_ONCE)
    }
}

@Singleton
class MqttPaymentNotice @Inject constructor(
    private val mqtt: MqttConnectionManager,
    private val rides: RideSync,
    private val tokens: TokenStore,
) : PaymentNotice {
    override suspend fun paid(rideId: String, method: String, amountKz: Long) {
        if (rideId.isBlank()) return
        rides.passengerConfirmed(rideId)
        val snapshot = rides.ride.value?.snapshot
        val driverId = snapshot?.driver?.id.orEmpty()
        val passengerId = tokens.passengerId().orEmpty()
        mqtt.publish(
            PassengerTopics.payment(rideId),
            paymentBody(rideId, method, amountKz, driverId, passengerId),
            MqttQos.AT_LEAST_ONCE,
        )
    }
}
