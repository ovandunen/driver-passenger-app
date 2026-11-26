package ao.ridehailing.passenger.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ao.ridehailing.passenger.core.data.WorkScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

class ReceiptWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}

class ReferralWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}

@Singleton
class AndroidWorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : WorkScheduler {
    override fun syncReceipt(rideId: String) {
        val request = OneTimeWorkRequestBuilder<ReceiptWorker>()
            .setInputData(workDataOf("rideId" to rideId))
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    override fun syncReferral() {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<ReferralWorker>().build())
    }
}
