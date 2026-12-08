package com.camai.android.ui.shell

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object CamaiWindowLayout {
    val RailBreakpoint: Dp = 600.dp

    fun useNavigationRail(width: Dp): Boolean = width >= RailBreakpoint
}
