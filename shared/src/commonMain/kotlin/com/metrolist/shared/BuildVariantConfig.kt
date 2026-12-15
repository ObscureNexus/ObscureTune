package com.metrolist.shared

/**
 * Settings that differ per app variant. The shared module is compiled once for every variant, so the app installs
 * them at startup from its own variant-specific build configuration.
 */
object BuildVariantConfig {
    private class Values(
        val lyprioBaseUrl: String,
        val lyprioHmacKey: String,
        val debug: Boolean,
    )

    @Volatile
    private var values: Values? = null

    fun install(
        lyprioBaseUrl: String,
        lyprioHmacKey: String,
        debug: Boolean,
    ) {
        values = Values(lyprioBaseUrl, lyprioHmacKey, debug)
    }

    val lyprioBaseUrl: String get() = installed().lyprioBaseUrl
    val lyprioHmacKey: String get() = installed().lyprioHmacKey
    val debug: Boolean get() = installed().debug

    private fun installed(): Values = checkNotNull(values) { "BuildVariantConfig.install must run before its values are read" }
}
