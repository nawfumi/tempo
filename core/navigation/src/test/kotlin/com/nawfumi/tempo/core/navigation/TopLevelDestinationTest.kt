package com.nawfumi.tempo.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelDestinationTest {

    @Test
    fun `application exposes exactly five top level destinations`() {
        assertEquals(5, TopLevelDestination.entries.size)
    }

    @Test
    fun `routes are unique`() {
        val routes = TopLevelDestination.entries.map { it.route }

        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun `fromRoute resolves every declared route`() {
        TopLevelDestination.entries.forEach { destination ->
            assertEquals(destination, TopLevelDestination.fromRoute(destination.route))
        }
    }

    @Test
    fun `fromRoute returns null for unknown routes`() {
        assertNull(TopLevelDestination.fromRoute("unknown"))
        assertNull(TopLevelDestination.fromRoute(null))
    }
}
