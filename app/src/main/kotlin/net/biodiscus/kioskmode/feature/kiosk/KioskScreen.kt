package net.biodiscus.kioskmode.feature.kiosk

import android.graphics.Bitmap
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import net.biodiscus.kioskmode.core.settings.ScreenOrientation

@Composable
internal fun KioskScreen(
    uiState: KioskUiState,
    onRefresh: () -> Unit,
    onPageLoaded: () -> Unit,
    onPageLoadFailed: () -> Unit,
) {
    when (uiState) {
        KioskUiState.Loading -> Unit
        is KioskUiState.Ready -> {
            LockOrientation(uiState.orientation)
            KioskWebView(uiState, onRefresh, onPageLoaded, onPageLoadFailed)
            if (uiState.isOffline) OfflineScreen(uiState.isRefreshing, onRefresh)
        }
    }
}

@Composable
private fun LockOrientation(orientation: ScreenOrientation) {
    val activity = checkNotNull(LocalActivity.current) { "The kiosk screen must be shown in an activity" }
    LaunchedEffect(orientation) {
        activity.requestedOrientation = orientation.toRequestedOrientation()
    }
}

@Composable
private fun KioskWebView(
    uiState: KioskUiState.Ready,
    onRefresh: () -> Unit,
    onPageLoaded: () -> Unit,
    onPageLoadFailed: () -> Unit,
) {
    var recoveryCount by remember { mutableIntStateOf(0) }

    key(uiState.startUrl, uiState.reloadCount, recoveryCount) {
        AndroidView(
            factory = { context ->
                val client = KioskWebViewClient(
                    onRenderProcessGone = { recoveryCount++ },
                    onPageLoaded = onPageLoaded,
                    onPageLoadFailed = onPageLoadFailed,
                )
                val webView = RefreshableWebView(context, client, onRefresh)
                webView.loadUrl(uiState.startUrl)
                webView
            },
            update = { webView -> webView.isRefreshing = uiState.isRefreshing },
            onRelease = RefreshableWebView::destroy,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private class KioskWebViewClient(
    private val onRenderProcessGone: () -> Unit,
    private val onPageLoaded: () -> Unit,
    private val onPageLoadFailed: () -> Unit,
) : WebViewClient() {

    private var hasMainFrameFailed = false

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        hasMainFrameFailed = false
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (!request.isForMainFrame) return
        hasMainFrameFailed = true
        onPageLoadFailed()
    }

    override fun onPageFinished(view: WebView, url: String) {
        if (!hasMainFrameFailed) onPageLoaded()
    }

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        onRenderProcessGone()
        return true
    }
}
