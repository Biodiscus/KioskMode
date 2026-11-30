package net.biodiscus.kioskmode.feature.kiosk

import android.content.Context
import android.webkit.RenderProcessGoneDetail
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
internal fun KioskScreen(uiState: KioskUiState) {
    when (uiState) {
        KioskUiState.Loading -> Unit
        is KioskUiState.Ready -> {
            LockOrientation(uiState.orientation)
            KioskWebView(uiState.startUrl)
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
private fun KioskWebView(startUrl: String) {
    var recoveryCount by remember { mutableIntStateOf(0) }

    key(startUrl, recoveryCount) {
        AndroidView(
            factory = { context -> createWebView(context, startUrl, onRenderProcessGone = { recoveryCount++ }) },
            onRelease = WebView::destroy,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun createWebView(context: Context, startUrl: String, onRenderProcessGone: () -> Unit): WebView {
    val webView = WebView(context)
    webView.settings.javaScriptEnabled = true
    webView.settings.domStorageEnabled = true
    webView.webViewClient = RenderRecoveryWebViewClient(onRenderProcessGone)
    webView.loadUrl(startUrl)
    return webView
}

private class RenderRecoveryWebViewClient(
    private val onRenderProcessGone: () -> Unit,
) : WebViewClient() {

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        onRenderProcessGone()
        return true
    }
}
