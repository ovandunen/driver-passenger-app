package ao.ridehailing.passenger.core.network

sealed interface NetworkResult<out T> {
    data class Success<T>(val value: T) : NetworkResult<T>
    data class Failure(val message: String = "", val code: String = "") : NetworkResult<Nothing>
}
