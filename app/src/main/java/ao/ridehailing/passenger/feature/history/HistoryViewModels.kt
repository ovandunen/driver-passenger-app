package ao.ridehailing.passenger.feature.history

import androidx.lifecycle.viewModelScope
import ao.ridehailing.passenger.core.architecture.BaseViewModel
import ao.ridehailing.passenger.core.data.HistoryRepository
import ao.ridehailing.passenger.core.data.ProfileRepository
import ao.ridehailing.passenger.core.data.WorkScheduler
import ao.ridehailing.passenger.core.model.HistoryFilter
import ao.ridehailing.passenger.core.model.TripDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUi(
    val trips: List<TripDetail> = emptyList(),
    val open: TripDetail? = null,
    val downloadName: String? = null,
)

@HiltViewModel
class TripHistoryViewModel @Inject constructor(
    private val history: HistoryRepository,
) : BaseViewModel<HistoryUi>(HistoryUi()) {

    fun load(filter: HistoryFilter) {
        viewModelScope.launch { setState(currentState.copy(trips = history.list(filter))) }
    }

    fun open(id: String) {
        viewModelScope.launch { setState(currentState.copy(open = history.detail(id))) }
    }

    fun close() {
        setState(currentState.copy(open = null))
    }

    fun download(id: String) {
        viewModelScope.launch {
            history.receipt(id, invoice = false)
            setState(currentState.copy(downloadName = "$id-recibo.pdf"))
        }
    }
}

data class ReceiptUi(val kind: String = "", val bytes: Int = 0)

@HiltViewModel
class ReceiptDownloadViewModel @Inject constructor(
    private val history: HistoryRepository,
    private val profiles: ProfileRepository,
    private val work: WorkScheduler,
) : BaseViewModel<ReceiptUi>(ReceiptUi()) {

    fun download(rideId: String) {
        viewModelScope.launch {
            val nif = profiles.load().nif
            val invoice = !nif.isNullOrBlank()
            val bytes = history.receipt(rideId, invoice)
            val kind = if (invoice) "fatura" else "recibo simplificado"
            work.syncReceipt(rideId)
            setState(ReceiptUi(kind, bytes.size))
        }
    }
}
