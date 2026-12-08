package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiInteractionTest {
    @Test
    fun `focus ring width matches the design spec`() {
        assertEquals(2.dp, CamaiInteractionDefaults.FocusRingWidth)
    }
}
