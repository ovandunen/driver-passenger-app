package ao.ridehailing.passenger.core.storage

interface TokenStore {
    fun save(token: String, passengerId: String, expiresAt: String)
    fun token(): String?
    fun passengerId(): String?
    fun clear()
}
