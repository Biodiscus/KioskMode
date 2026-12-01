package net.biodiscus.kioskmode.testing

import net.biodiscus.kioskmode.core.network.DeviceAddressProvider

internal class FakeDeviceAddressProvider(private val ipAddress: String? = "192.168.1.77") : DeviceAddressProvider {

    override fun findIpAddress(): String? = ipAddress
}
