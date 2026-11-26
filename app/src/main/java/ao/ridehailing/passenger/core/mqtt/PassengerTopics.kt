package ao.ridehailing.passenger.core.mqtt

object PassengerTopics {
    fun status(passengerId: String) = "passenger/$passengerId/status"

    fun rideStatus(passengerId: String) = "passenger/$passengerId/ride-status"

    fun rideRequest(passengerId: String) = "passenger/$passengerId/ride-request"

    fun cityRideRequests() = "city/luanda/ride-requests"

    fun systemHealth() = "system/health"

    fun state(rideId: String) = "ride/$rideId/state"

    fun location(rideId: String) = "ride/$rideId/location"

    fun chat(rideId: String) = "ride/$rideId/chat"

    fun payment(rideId: String) = "ride/$rideId/payment"

    fun forbidden(topic: String): Boolean = topic.startsWith("driver/") ||
        topic.endsWith("/offer") ||
        topic.endsWith("/accept") ||
        topic.endsWith("/decline")
}

object CallTopics {
    fun request(rideId: String) = "ride/$rideId/call/request"

    fun response(rideId: String) = "ride/$rideId/call/response"

    fun end(rideId: String) = "ride/$rideId/call/end"

    fun quality(rideId: String) = "ride/$rideId/call/quality"
}

object PassengerSubscriptions {
    fun all(passengerId: String, rideId: String?): List<Pair<String, Int>> {
        val topics = mutableListOf(
            PassengerTopics.rideStatus(passengerId),
            PassengerTopics.systemHealth(),
            "city/luanda/drivers",
        )
        if (rideId != null) {
            topics += listOf(
                PassengerTopics.state(rideId),
                PassengerTopics.location(rideId),
                PassengerTopics.chat(rideId),
                PassengerTopics.payment(rideId),
                CallTopics.response(rideId),
                CallTopics.end(rideId),
                CallTopics.quality(rideId),
            )
        }
        return topics.filterNot(PassengerTopics::forbidden).map { it to QosPolicy.of(it) }
    }
}
