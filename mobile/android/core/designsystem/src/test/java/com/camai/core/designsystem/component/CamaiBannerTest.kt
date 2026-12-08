package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiBannerTest {
    @Test
    fun `banner and snackbar metrics match the design spec`() {
        assertEquals(12.dp, CamaiBannerDefaults.Radius)
        assertEquals(16.dp, CamaiBannerDefaults.Padding)
        assertEquals(12.dp, CamaiBannerDefaults.SnackbarRadius)
        assertEquals(16.dp, CamaiBannerDefaults.SnackbarPadding)
        assertEquals(2, CamaiBannerDefaults.SnackbarMaxLines)
    }
}
