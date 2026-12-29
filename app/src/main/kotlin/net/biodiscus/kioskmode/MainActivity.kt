package net.biodiscus.kioskmode

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import android.webkit.CookieManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import net.biodiscus.kioskmode.core.admin.KioskLockdown
import net.biodiscus.kioskmode.feature.kiosk.KioskViewModel
import net.biodiscus.kioskmode.feature.kiosk.ScreenViewModel
import net.biodiscus.kioskmode.feature.settings.SettingsViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    internal lateinit var kioskLockdown: KioskLockdown

    private val kioskViewModel: KioskViewModel by viewModels()
    private val
            settingsViewModel: SettingsViewModel by viewModels()
    private val screenViewModel: ScreenViewModel by viewModels()

    private val cameraPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            screenViewModel.onCameraPermissionChanged(isGranted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        kioskLockdown.lockDown(this)
        requestCameraPermissionIfMissing()
        setContent {
            KioskTheme {
                KioskApp(kioskViewModel, settingsViewModel, screenViewModel)
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        // WebView reads light or dark from the activity theme, which Android leaves stale when we handle uiMode ourselves.
        theme.rebase()
        super.onConfigurationChanged(newConfig)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) screenViewModel.onTouch()
        return super.dispatchTouchEvent(event)
    }

    override fun onStop() {
        super.onStop()
        CookieManager.getInstance().flush()
    }

    private fun requestCameraPermissionIfMissing() {
        val isGranted = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        screenViewModel.onCameraPermissionChanged(isGranted)
        if (!isGranted) cameraPermissionRequest.launch(Manifest.permission.CAMERA)
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
