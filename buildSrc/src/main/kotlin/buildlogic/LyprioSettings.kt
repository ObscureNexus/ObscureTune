package buildlogic

import java.net.URI
import java.util.Base64

object LyprioSettings {
    /** Checks the Lyprio endpoint and signing key; plain HTTP is allowed only for the debug build type. */
    fun check(
        baseUrl: String,
        hmacKey: String,
        debug: Boolean,
    ): Pair<String, String> {
        require(baseUrl.isBlank() == hmacKey.isBlank()) {
            "LYPRIO_BASE_URL and LYPRIO_HMAC_KEY must be configured together"
        }
        if (baseUrl.isNotBlank()) {
            val uri = URI(baseUrl)
            require(
                !uri.host.isNullOrBlank() &&
                    uri.rawUserInfo == null &&
                    uri.rawQuery == null &&
                    uri.rawFragment == null &&
                    (
                        (uri.scheme == "https" && (uri.port == -1 || uri.port == 443)) ||
                            (debug && uri.scheme == "http")
                    ),
            ) { "LYPRIO_BASE_URL must use HTTPS on port 443; HTTP is allowed only in debug builds" }
            require(Base64.getDecoder().decode(hmacKey).size == 32) {
                "LYPRIO_HMAC_KEY must be a base64-encoded 32-byte key"
            }
        }
        return baseUrl to hmacKey
    }
}
