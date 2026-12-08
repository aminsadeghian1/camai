package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiCardTest {
    @Test
    fun `card metrics match the design spec`() {
        assertEquals(20.dp, CamaiCardDefaults.Radius)
        assertEquals(24.dp, CamaiCardDefaults.FeatureRadius)
        assertEquals(12.dp, CamaiCardDefaults.BodyPadding)
        assertEquals(1.dp, CamaiCardDefaults.Border)
        assertEquals(2.dp, CamaiCardDefaults.FocusBorder)
        assertEquals(0.98f, CamaiCardDefaults.PressedScale, 0f)
        assertEquals(4f / 3f, CamaiCardDefaults.MediaAspectRatio, 0f)
    }
}
