package com.camai.core.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiButtonTest {

    @Test
    fun buttonSizes_matchDesignAuthority() {
        assertEquals(52.dp, CamaiButtonSize.Default.height)
        assertEquals(24.dp, CamaiButtonSize.Default.horizontalPadding)
        assertEquals(44.dp, CamaiButtonSize.Compact.height)
        assertEquals(24.dp, CamaiButtonSize.Compact.horizontalPadding)
        assertEquals(40.dp, CamaiButtonSize.Small.height)
        assertEquals(20.dp, CamaiButtonSize.Small.horizontalPadding)
    }

    @Test
    fun buttonStyles_coverApprovedFamily() {
        assertEquals(
            listOf("Primary", "Secondary", "Text", "Destructive"),
            CamaiButtonStyle.entries.map { it.name },
        )
    }
}
