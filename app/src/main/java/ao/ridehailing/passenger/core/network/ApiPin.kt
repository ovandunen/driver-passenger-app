package ao.ridehailing.passenger.core.network

import okhttp3.CertificatePinner

object ApiHost {
    fun of(url: String): String = url.substringAfter("://").substringBefore("/").substringBefore(":")
}

object ApiPin {
    fun pinner(host: String, pin: String): CertificatePinner? {
        if (host.isBlank() || pin.isBlank()) return null
        return CertificatePinner.Builder().add(host, "sha256/$pin").build()
    }
}
