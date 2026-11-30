package net.biodiscus.kioskmode.core.admin

import android.app.Activity
import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class KioskLockdown @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val devicePolicyManager = context.getSystemService(DevicePolicyManager::class.java)
    private val adminComponent = ComponentName(context, KioskDeviceAdminReceiver::class.java)

    fun lockDown(activity: Activity) {
        if (!devicePolicyManager.isDeviceOwnerApp(context.packageName)) return

        allowLockTaskForThisApp()
        grantCameraPermission()
        hideAllSystemNavigation()
        disableLockScreen()
        becomeHomeApp(activity.componentName)
        activity.startLockTask()
    }

    private fun allowLockTaskForThisApp() {
        devicePolicyManager.setLockTaskPackages(adminComponent, arrayOf(context.packageName))
    }

    private fun grantCameraPermission() {
        val isGranted = devicePolicyManager.setPermissionGrantState(
            adminComponent,
            context.packageName,
            Manifest.permission.CAMERA,
            DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED,
        )
        check(isGranted) { "The camera permission could not be granted" }
    }

    private fun hideAllSystemNavigation() {
        devicePolicyManager.setLockTaskFeatures(adminComponent, DevicePolicyManager.LOCK_TASK_FEATURE_NONE)
    }

    private fun disableLockScreen() {
        val isDisabled = devicePolicyManager.setKeyguardDisabled(adminComponent, true)
        check(isDisabled) { "The lock screen could not be disabled, remove the screen lock from the device" }
    }

    private fun becomeHomeApp(homeActivity: ComponentName) {
        val homeFilter = IntentFilter(Intent.ACTION_MAIN)
        homeFilter.addCategory(Intent.CATEGORY_HOME)
        homeFilter.addCategory(Intent.CATEGORY_DEFAULT)
        devicePolicyManager.addPersistentPreferredActivity(adminComponent, homeFilter, homeActivity)
    }
}
