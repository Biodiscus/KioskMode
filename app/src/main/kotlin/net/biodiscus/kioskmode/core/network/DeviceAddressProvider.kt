package net.biodiscus.kioskmode.core.network

internal interface DeviceAddressProvider {
    fun findIpAddress(): String?
}
