package net.biodiscus.kioskmode.feature.kiosk

import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

internal class RefreshableWebView(
    context: Context,
    client: WebViewClient,
    onRefresh: () -> Unit,
) : SwipeRefreshLayout(context) {

    private val webView = WebView(context)

    init {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = client
        addView(webView)
        setOnRefreshListener { onRefresh() }
    }

    fun loadUrl(url: String) = webView.loadUrl(url)

    fun destroy() = webView.destroy()
}
