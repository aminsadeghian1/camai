package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiImageTest {
    @Test
    fun `image container metrics match the design spec`() {
        assertEquals(8.dp, CamaiImageDefaults.TileRadius)
        assertEquals(0.75f, CamaiImageDefaults.PhotoAspectRatio)
        assertEquals(1f, CamaiImageDefaults.GalleryAspectRatio)
        assertEquals(24.dp, CamaiImageDefaults.SelectionBadgeSize)
        assertEquals(32.dp, CamaiImageDefaults.PlaceholderIconSize)
        assertEquals(28.dp, CamaiImageDefaults.ExifChipHeight)
        assertEquals(56.dp, CamaiImageDefaults.ViewerTopBarHeight)
    }
}
