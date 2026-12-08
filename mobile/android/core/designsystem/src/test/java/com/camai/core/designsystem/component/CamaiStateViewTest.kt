package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiStateViewTest {
    @Test
    fun `state view metrics match the design spec`() {
        assertEquals(48.dp, CamaiStateDefaults.IconSize)
        assertEquals(360.dp, CamaiStateDefaults.MaxContentWidth)
        assertEquals(16.dp, CamaiStateDefaults.IconTextGap)
        assertEquals(24.dp, CamaiStateDefaults.TextActionGap)
        assertEquals(24.dp, CamaiStateDefaults.LoadingIndicatorSize)
        assertEquals(12.dp, CamaiStateDefaults.PendingBadgePadding)
    }
}
