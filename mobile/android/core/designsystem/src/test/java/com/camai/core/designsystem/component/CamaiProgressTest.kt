package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiProgressTest {
    @Test
    fun `progress and skeleton metrics match the design spec`() {
        assertEquals(6.dp, CamaiProgressDefaults.BarHeight)
        assertEquals(24.dp, CamaiProgressDefaults.CircularSize)
        assertEquals(4.dp, CamaiProgressDefaults.RingStroke)
        assertEquals(96.dp, CamaiProgressDefaults.ScoreRingSize)
        assertEquals(4.dp, CamaiProgressDefaults.ScoreStroke)
        assertEquals(400, CamaiProgressDefaults.AnimationMillis)
        assertEquals(1200, CamaiProgressDefaults.SkeletonShimmerMillis)
        assertEquals(12.dp, CamaiProgressDefaults.SkeletonRadius)
    }
}
