package ao.ridehailing.passenger.feature.ride

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.RideRepository
import ao.ridehailing.passenger.core.model.RidePhase
import ao.ridehailing.passenger.core.model.RideSnapshot
import ao.ridehailing.passenger.core.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArrivedUi(
    val plate: String = "",
    val remainingSec: Int = 300,
    val noShow: Boolean = false,
    val boarding: Boolean = false,
)

@HiltViewModel
class DriverArrivedViewModel @Inject constructor() : BaseViewModel<ArrivedUi>(ArrivedUi()) {
    fun onArrived(plate: String, arrivedAtMs: Long, now: Long) {
        val left = ((arrivedAtMs + 5 * 60 * 1000L) - now).coerceAtLeast(0) / 1000
        setState(ArrivedUi(plate = plate, remainingSec = left.toInt()))
    }

    fun tick(arrivedAtMs: Long, now: Long) {
        val left = ((arrivedAtMs + 5 * 60 * 1000L) - now).coerceAtLeast(0) / 1000
        setState(currentState.copy(remainingSec = left.toInt()))
    }

    fun onPhase(phase: RidePhase) {
        setState(
            currentState.copy(
                noShow = phase == RidePhase.NO_SHOW,
                boarding = phase == RidePhase.BOARDING || phase == RidePhase.IN_TRIP,
            ),
        )
    }
}

data class InTripUi(
    val eta: Int = 0,
    val shareUrl: String = "",
    val cancelVisible: Boolean = false,
)

@HiltViewModel
class InTripViewModel @Inject constructor(
    private val rides: RideRepository,
) : BaseViewModel<InTripUi>(InTripUi(cancelVisible = false)) {
    fun show(snapshot: RideSnapshot) {
        setState(InTripUi(eta = snapshot.etaMax, shareUrl = snapshot.shareUrl.orEmpty(), cancelVisible = false))
    }

    fun onEta(minutes: Int) {
        setState(currentState.copy(eta = minutes))
    }

    fun share(rideId: String) {
        viewModelScope.launch {
            when (val result = rides.share(rideId)) {
                is NetworkResult.Success -> setState(currentState.copy(shareUrl = result.value, cancelVisible = false))
                is NetworkResult.Failure -> Unit
            }
        }
    }
}
