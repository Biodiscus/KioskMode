package net.biodiscus.kioskmode

import android.os.Bundle
import android.webkit.CookieManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import net.biodiscus.kioskmode.feature.kiosk.KioskScreen
import net.biodiscus.kioskmode.feature.kiosk.KioskViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val kioskViewModel: KioskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val uiState by kioskViewModel.uiState.collectAsStateWithLifecycle()
            MaterialTheme {
                KioskScreen(
                    uiState = uiState,
                    onRefresh = kioskViewModel::onRefresh,
                    onPageLoaded = kioskViewModel::onPageLoaded,
                    onPageLoadFailed = kioskViewModel::onPageLoadFailed,
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onStop() {
        super.onStop()
        CookieManager.getInstance().flush()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
