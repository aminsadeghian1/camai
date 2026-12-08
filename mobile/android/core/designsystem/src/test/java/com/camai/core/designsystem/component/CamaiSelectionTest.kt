package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiSelectionTest {
    @Test
    fun `selection metrics match the design spec`() {
        assertEquals(36.dp, CamaiSelectionDefaults.ChipHeight)
        assertEquals(40.dp, CamaiSelectionDefaults.SegmentedHeight)
        assertEquals(12.dp, CamaiSelectionDefaults.SegmentedRadius)
        assertEquals(2.dp, CamaiSelectionDefaults.TabUnderline)
    }
}
