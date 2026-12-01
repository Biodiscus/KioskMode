package net.biodiscus.kioskmode.core.network

import android.net.ConnectivityManager
import javax.inject.Inject

internal class ConnectivityDeviceAddressProvider @Inject constructor(
    private val connectivityManager: ConnectivityManager,
) : DeviceAddressProvider {

    override fun findIpAddress(): String? {
        val activeNetwork = connectivityManager.activeNetwork ?: return null
        val linkProperties = connectivityManager.getLinkProperties(activeNetwork) ?: return null
        val addresses = linkProperties.linkAddresses.map { linkAddress -> linkAddress.address }
        return findFirstIpv4Address(addresses)
    }
}
