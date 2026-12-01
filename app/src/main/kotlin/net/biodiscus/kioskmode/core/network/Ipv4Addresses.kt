package net.biodiscus.kioskmode.core.network

import java.net.Inet4Address
import java.net.InetAddress

internal fun findFirstIpv4Address(addresses: List<InetAddress>): String? =
    addresses.filterIsInstance<Inet4Address>().firstOrNull()?.hostAddress
