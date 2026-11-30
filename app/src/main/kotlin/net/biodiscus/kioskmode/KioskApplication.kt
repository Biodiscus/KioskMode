package net.biodiscus.kioskmode

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import net.biodiscus.kioskmode.core.controlapi.ControlServer

@HiltAndroidApp
class KioskApplication : Application() {

    @Inject
    internal lateinit var controlServer: ControlServer

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { controlServer.run() }
    }
}
