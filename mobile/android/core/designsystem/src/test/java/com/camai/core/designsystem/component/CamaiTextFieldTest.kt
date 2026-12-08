package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiTextFieldTest {
    @Test
    fun `input metrics match the design spec`() {
        assertEquals(52.dp, CamaiTextFieldDefaults.Height)
        assertEquals(48.dp, CamaiTextFieldDefaults.SearchHeight)
        assertEquals(16.dp, CamaiTextFieldDefaults.Radius)
        assertEquals(1.dp, CamaiTextFieldDefaults.RestingBorder)
        assertEquals(1.5.dp, CamaiTextFieldDefaults.FocusBorder)
    }
}
