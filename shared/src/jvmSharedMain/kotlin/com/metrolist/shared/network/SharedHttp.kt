package com.metrolist.shared.network

import com.metrolist.shared.settings.Settings
import com.metrolist.shared.youtube.playback.ExtractionHttpCooldown
import com.metrolist.shared.youtube.playback.PlaybackEventKind
import com.metrolist.shared.youtube.playback.PlaybackEventLog
import com.metrolist.shared.youtube.playback.YouTubeAddressFamily
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.EventListener
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

actual val sharedHttpTransportHandlesFailures = true

actual fun Throwable.isHttpTransportException(): Boolean = this is IOException

/** Offline mode: no request leaves the app; cached and downloaded songs play from storage. */
private object OfflineModeInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (Settings.shared.offlineMode) throw IOException("Offline mode is on")
        return chain.proceed(chain.request())
    }
}

/** Unpins a network whose IPv4 cannot connect at all, so that a pinned family without a route does not cost every track. */
private object YouTubeConnectGuard : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        try {
            chain.proceed(chain.request())
        } catch (error: ConnectException) {
            YouTubeAddressFamily.onConnectFailed(chain.request().url.host)
            throw error
        } catch (error: NoRouteToHostException) {
            YouTubeAddressFamily.onConnectFailed(chain.request().url.host)
            throw error
        }
}

val sharedOkHttpClient: OkHttpClient by lazy {
    val client =
        OkHttpClient
            .Builder()
            .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
            .dns(PreferIpv4Dns)
            .addInterceptor(OfflineModeInterceptor)
            .addInterceptor(YouTubeConnectGuard)
            .eventListenerFactory {
                object : EventListener() {
                    override fun callFailed(
                        call: Call,
                        ioe: IOException,
                    ) {
                        if (Settings.shared.offlineMode || !shouldLogHttpCallFailure(call.isCanceled(), ioe)) return
                        PlaybackEventLog.error(
                            PlaybackEventKind.NETWORK,
                            "HttpClient",
                            "HTTP call failed for ${call.request().url.host}",
                            ioe,
                        )
                    }
                }
            }.build()
    // The API client derived from this one shares its pool, so one eviction covers both.
    YouTubeAddressFamily.evictConnections = { connectionEviction.execute { client.connectionPool.evictAll() } }
    client
}

/** Closing a pooled TLS socket writes to the network, which the main thread must not do; the failure handler runs there. */
private val connectionEviction: ExecutorService =
    Executors.newSingleThreadExecutor { task -> Thread(task, "http-connection-eviction").apply { isDaemon = true } }

/** Lists IPv4 addresses first when the user asked for it; read per lookup, so the switch works at once. */
private object PreferIpv4Dns : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        val all = Dns.SYSTEM.lookup(hostname)
        if (YouTubeAddressFamily.isYouTubeHost(hostname) && YouTubeAddressFamily.ipv4Only()) {
            // A host without an IPv4 address keeps all of its own: a fetch over the wrong family can still work.
            return all.filterIsInstance<Inet4Address>().ifEmpty { all }
        }
        if (!Settings.shared.preferIpv4) return all
        return all.filterIsInstance<Inet4Address>() + all.filterNot { it is Inet4Address }
    }
}

internal fun shouldLogHttpCallFailure(
    callWasCanceled: Boolean,
    error: IOException,
): Boolean =
    !callWasCanceled ||
        error is SocketTimeoutException ||
        (error is InterruptedIOException && error.message == "timeout")

internal expect fun apiOkHttpClient(): OkHttpClient

/** Share the Ktor engine; closing a client-owned engine would shut down the shared OkHttp dispatcher. */
val sharedHttpEngine: HttpClientEngine by lazy {
    OkHttp.create { preconfigured = apiOkHttpClient() }
}

actual fun createHttpClient(): HttpClient =
    HttpClient(sharedHttpEngine) {
        install(HttpFailureLog) { transportHandledByEngine = true }
        install(ExtractionHttpCooldown)
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                },
            )
        }
        install(WebSockets)
        install(ContentEncoding) {
            gzip(0.9F)
            deflate(0.8F)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
        expectSuccess = false
    }
