package ao.ridehailing.passenger.core.security

import java.security.MessageDigest
import java.util.Base64

class CertPinCheck {
    fun matches(encodedCert: ByteArray, pinBase64: String): Boolean {
        if (pinBase64.isBlank()) return false
        val digest = MessageDigest.getInstance("SHA-256").digest(encodedCert)
        return Base64.getEncoder().encodeToString(digest) == pinBase64
    }
}
