package net.biodiscus.kioskmode.feature.menu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SideMenuStateTest {

    private val menuState = SideMenuState(menuWidthPixels = 200f)

    @Test
    fun `is hidden before anything is dragged`() {
        assertFalse(menuState.isVisible)
    }

    @Test
    fun `follows the finger while dragging`() {
        menuState.dragBy(30f)
        menuState.dragBy(20f)

        assertEquals(50f, menuState.revealedPixels, 0f)
        assertTrue(menuState.isVisible)
    }

    @Test
    fun `never reveals more than the menu width`() {
        menuState.dragBy(500f)

        assertEquals(1f, menuState.revealedFraction, 0f)
    }

    @Test
    fun `never reveals less than nothing when dragged back to the left`() {
        menuState.dragBy(40f)
        menuState.dragBy(-100f)

        assertFalse(menuState.isVisible)
    }

    @Test
    fun `opens when released after dragging half of the menu`() {
        menuState.dragBy(100f)

        assertTrue(menuState.shouldOpenWhenReleased)
    }

    @Test
    fun `closes when released before dragging half of the menu`() {
        menuState.dragBy(99f)

        assertFalse(menuState.shouldOpenWhenReleased)
    }
}
