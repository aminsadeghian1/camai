package com.camai.android.ui.shell

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CamaiWindowLayoutTest {

    @Test
    fun `phones keep the bottom bar`() {
        assertFalse(CamaiWindowLayout.useNavigationRail(360.dp))
        assertFalse(CamaiWindowLayout.useNavigationRail(599.dp))
    }

    @Test
    fun `medium and expanded widths use the rail`() {
        assertTrue(CamaiWindowLayout.useNavigationRail(600.dp))
        assertTrue(CamaiWindowLayout.useNavigationRail(840.dp))
    }
}
