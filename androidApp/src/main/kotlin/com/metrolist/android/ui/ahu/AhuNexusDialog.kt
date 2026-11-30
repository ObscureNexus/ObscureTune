/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.about_nexus_close
import com.metrolist.shared.generated.resources.about_nexus_unavailable
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource
import java.io.ByteArrayInputStream

/** The page background of the Obscure Nexus start page, so the dialog has no seam before the page paints. */
private val NexusSurface = Color(0xFF160326)

/** Fixed, never resolved host: requests for it are answered from the app assets and nothing else loads. */
private const val NEXUS_HOST = "obscure-nexus.invalid"
private const val NEXUS_ASSET_DIR = "obscure-nexus"
private const val NEXUS_START_PAGE = "index.html"

/**
 * Full-screen dialog that runs the Obscure Nexus start page (gravity lens animation and poem) from the app assets.
 * The web view answers every request from the assets and refuses all others, so nothing is loaded from the network.
 */
@Composable
internal fun AhuNexusDialog(onClose: () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize().background(NexusSurface)) {
            val context = LocalContext.current
            // Without a web view implementation (some head units) creating the view throws.
            val webView = remember { runCatching { createNexusWebView(context) }.getOrNull() }
            if (webView == null) {
                Text(
                    text = stringResource(Res.string.about_nexus_unavailable),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
            } else {
                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    onRelease = { it.destroy() },
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopStart).windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Close,
                    contentDescription = stringResource(Res.string.about_nexus_close),
                    tint = Color.White,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createNexusWebView(context: Context): WebView =
    WebView(context).apply {
        setBackgroundColor(NexusSurface.toArgb())
        settings.javaScriptEnabled = true
        // The poem keeps its auto-scroll state in sessionStorage.
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.blockNetworkLoads = true
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        webViewClient = NexusWebViewClient(context.applicationContext)
        loadUrl("https://$NEXUS_HOST/$NEXUS_START_PAGE")
    }

private class NexusWebViewClient(
    private val context: Context,
) : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView,
        request: WebResourceRequest,
    ): Boolean = true

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest,
    ): WebResourceResponse {
        val name =
            request.url.path
                .orEmpty()
                .trimStart('/')
                .ifEmpty { NEXUS_START_PAGE }
        val allowed = request.url.host == NEXUS_HOST && name in NEXUS_FILES
        val stream = if (allowed) runCatching { context.assets.open("$NEXUS_ASSET_DIR/$name") }.getOrNull() else null
        return if (stream != null) {
            WebResourceResponse(mimeTypeFor(name), "utf-8", stream)
        } else {
            WebResourceResponse("text/plain", "utf-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
        }
    }
}

private val NEXUS_FILES = setOf(NEXUS_START_PAGE, "home-gravity-lens.css", "home-gravity-lens.js", "home-poem-loop.js")

private fun mimeTypeFor(name: String): String =
    when (name.substringAfterLast('.')) {
        "css" -> "text/css"
        "js" -> "application/javascript"
        else -> "text/html"
    }
