package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiNavigationTest {
    @Test
    fun `navigation metrics match the design spec`() {
        assertEquals(64.dp, CamaiNavigationDefaults.BottomBarHeight)
        assertEquals(28.dp, CamaiNavigationDefaults.BottomBarRadius)
        assertEquals(16.dp, CamaiNavigationDefaults.BottomBarHorizontalMargin)
        assertEquals(12.dp, CamaiNavigationDefaults.BottomBarBottomMargin)
        assertEquals(96.dp, CamaiNavigationDefaults.RailWidth)
        assertEquals(56.dp, CamaiNavigationDefaults.TopBarHeight)
        assertEquals(5, CamaiNavigationDefaults.MaxBottomItems)
    }
}
