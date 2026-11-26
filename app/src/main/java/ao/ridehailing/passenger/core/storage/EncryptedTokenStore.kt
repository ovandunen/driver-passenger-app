package ao.ridehailing.passenger.core.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import ao.ridehailing.passenger.BuildConfig

class EncryptedTokenStore(
    context: Context,
) : TokenStore {
    private val preferences: SharedPreferences = EncryptedSharedPreferences.create(
        FILE_NAME,
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    init {
        if (BuildConfig.DEV_BYPASS_LOGIN && token().isNullOrBlank()) {
            save("dev-bypass-token", BuildConfig.DEV_PASSENGER_ID, "2099-01-01T00:00:00Z")
        }
    }

    override fun save(token: String, passengerId: String, expiresAt: String) {
        preferences.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_PASSENGER_ID, passengerId)
            .putString(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    override fun token(): String? = preferences.getString(KEY_TOKEN, null)

    override fun passengerId(): String? = preferences.getString(KEY_PASSENGER_ID, null)

    override fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val FILE_NAME = "passenger_auth"
        const val KEY_TOKEN = "dev_token"
        const val KEY_PASSENGER_ID = "passenger_id"
        const val KEY_EXPIRES_AT = "expires_at"
    }
}
