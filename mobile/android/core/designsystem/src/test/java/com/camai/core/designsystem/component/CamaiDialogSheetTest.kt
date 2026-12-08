package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiDialogSheetTest {
    @Test
    fun `dialog and sheet metrics match the design spec`() {
        assertEquals(28.dp, CamaiDialogDefaults.Radius)
        assertEquals(24.dp, CamaiDialogDefaults.Padding)
        assertEquals(560.dp, CamaiDialogDefaults.MaxWidth)
        assertEquals(32.dp, CamaiBottomSheetDefaults.TopRadius)
        assertEquals(24.dp, CamaiBottomSheetDefaults.HorizontalPadding)
        assertEquals(20.dp, CamaiBottomSheetDefaults.BottomPadding)
        assertEquals(32.dp, CamaiBottomSheetDefaults.HandleWidth)
        assertEquals(4.dp, CamaiBottomSheetDefaults.HandleHeight)
    }
}
