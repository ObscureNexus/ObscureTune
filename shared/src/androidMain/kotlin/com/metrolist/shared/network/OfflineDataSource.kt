package com.metrolist.shared.network

import android.net.Uri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import com.metrolist.shared.settings.Settings
import java.io.IOException

/** Media3 opens streams outside the shared HTTP client; in offline mode this refuses every http and https request. */
@UnstableApi
fun DataSource.Factory.offlineGuarded(): DataSource.Factory = DataSource.Factory { OfflineGuardDataSource(createDataSource()) }

@UnstableApi
private class OfflineGuardDataSource(
    private val upstream: DataSource,
) : DataSource {
    override fun addTransferListener(transferListener: TransferListener) = upstream.addTransferListener(transferListener)

    override fun open(dataSpec: DataSpec): Long {
        val scheme = dataSpec.uri.scheme
        if (Settings.shared.offlineMode && (scheme == "http" || scheme == "https")) throw IOException("Offline mode is on")
        return upstream.open(dataSpec)
    }

    override fun read(
        buffer: ByteArray,
        offset: Int,
        length: Int,
    ): Int = upstream.read(buffer, offset, length)

    override fun getUri(): Uri? = upstream.uri

    override fun getResponseHeaders(): Map<String, List<String>> = upstream.responseHeaders

    override fun close() = upstream.close()
}
