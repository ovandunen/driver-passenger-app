package ao.ridehailing.passenger.feature.ride

import androidx.lifecycle.ViewModel
import ao.ridehailing.passenger.core.data.DevAdvance
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DevAdvanceHolder @Inject constructor(
    val advance: DevAdvance,
) : ViewModel()
