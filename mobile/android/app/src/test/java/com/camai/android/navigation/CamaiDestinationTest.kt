package com.camai.android.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class CamaiDestinationTest {

    @Test
    fun `all destinations have unique routes`() {
        val routes = CamaiDestination.all.map { destination -> destination.route }

        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun `home is the start destination`() {
        assertEquals("home", CamaiDestination.start.route)
    }

    @Test
    fun `all required areas are present`() {
        val expected = setOf(
            "auth",
            "home",
            "smart_camera",
            "learning",
            "practice",
            "photo_lab",
            "photo_library",
            "ai_teacher",
            "profile",
            "not_found",
        )

        assertEquals(expected, CamaiDestination.all.map { it.route }.toSet())
    }

    @Test
    fun `registry resolves every registered route`() {
        CamaiDestination.all.forEach { destination ->
            assertEquals(destination, CamaiDestination.fromRoute(destination.route))
        }
    }

    @Test
    fun `registry rejects unknown and null routes`() {
        assertNull(CamaiDestination.fromRoute("does_not_exist"))
        assertNull(CamaiDestination.fromRoute(null))
    }

    @Test
    fun `top level has five tabs with camera in the centre`() {
        val topLevel = CamaiDestination.topLevel

        assertEquals(5, topLevel.size)
        assertEquals(CamaiDestination.SmartCamera, topLevel[2])
        assertEquals(
            listOf(
                CamaiDestination.Home,
                CamaiDestination.Learning,
                CamaiDestination.SmartCamera,
                CamaiDestination.Practice,
                CamaiDestination.Profile,
            ),
            topLevel,
        )
        assertEquals(true, topLevel.all { it in CamaiDestination.all })
    }

    @Test
    fun `not found is not a tab placeholder`() {
        assertEquals(false, CamaiDestination.NotFound in CamaiDestination.placeholders)
    }

    @Test
    fun `top level routes are registered and contextual routes are not`() {
        assertTrue(CamaiDestination.all.containsAll(CamaiDestination.topLevel))
        assertFalse(CamaiDestination.topLevel.contains(CamaiDestination.Auth))
        assertFalse(CamaiDestination.topLevel.contains(CamaiDestination.PhotoLab))
        assertFalse(CamaiDestination.topLevel.contains(CamaiDestination.PhotoLibrary))
        assertFalse(CamaiDestination.topLevel.contains(CamaiDestination.AiTeacher))
        assertFalse(CamaiDestination.topLevel.contains(CamaiDestination.NotFound))
    }

    @Test
    fun `every placeholder has a distinct route and label`() {
        val routes = CamaiDestination.placeholders.map { destination -> destination.route }
        val labels = CamaiDestination.placeholders.map { destination -> destination.labelRes }

        assertEquals(routes.size, routes.toSet().size)
        assertEquals(labels.size, labels.toSet().size)
    }
}
