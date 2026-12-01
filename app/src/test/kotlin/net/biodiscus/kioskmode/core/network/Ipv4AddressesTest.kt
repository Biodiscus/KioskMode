package net.biodiscus.kioskmode.core.network

import java.net.InetAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class Ipv4AddressesTest {

    private val ipv4Address = InetAddress.getByName("192.168.1.77")
    private val ipv6Address = InetAddress.getByName("fe80::1")

    @Test
    fun `finds the ipv4 address`() {
        assertEquals("192.168.1.77", findFirstIpv4Address(listOf(ipv4Address)))
    }

    @Test
    fun `skips ipv6 addresses`() {
        assertEquals("192.168.1.77", findFirstIpv4Address(listOf(ipv6Address, ipv4Address)))
    }

    @Test
    fun `finds nothing when there is only an ipv6 address`() {
        assertNull(findFirstIpv4Address(listOf(ipv6Address)))
    }

    @Test
    fun `finds nothing when there are no addresses`() {
        assertNull(findFirstIpv4Address(emptyList()))
    }
}
