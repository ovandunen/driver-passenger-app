package ao.ridehailing.passenger.core.data

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.model.Place
import javax.inject.Inject
import javax.inject.Singleton

interface DevFlags {
    val bypassLogin: Boolean
    val passengerId: String
    val passengerName: String
}

@Singleton
class BuildDevFlags @Inject constructor() : DevFlags {
    override val bypassLogin: Boolean = BuildConfig.DEV_BYPASS_LOGIN
    override val passengerId: String = BuildConfig.DEV_PASSENGER_ID
    override val passengerName: String = BuildConfig.DEV_PASSENGER_NAME
}

@Singleton
class TripDraft @Inject constructor() {
    var pickup: Place = ao.ridehailing.passenger.core.data.PilotData.luanda
    var destination: Place? = null
    var method: String = "CASH"
    var token: String? = null
    var armRequest: Boolean = false
}
