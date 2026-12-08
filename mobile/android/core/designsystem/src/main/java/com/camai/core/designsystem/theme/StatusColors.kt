package com.camai.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * Layer-1 status values from `DESIGN.md` §3.5. They feed
 * [CamaiExtendedColors]; consumers read the semantic roles, never these values.
 */
internal object CamaiStatusPrimitives {

    internal object Dark {
        val Success = Color(0xFF9AD6A0)
        val OnSuccess = Color(0xFF0A2417)
        val SuccessContainer = Color(0xFF173A26)
        val OnSuccessContainer = Color(0xFFB8F0D4)
        val Warning = Color(0xFFF2C46B)
        val OnWarning = Color(0xFF2A1A00)
        val WarningContainer = Color(0xFF4A3315)
        val OnWarningContainer = Color(0xFFFFE7C2)
        val Info = Color(0xFF9CC4E4)
        val OnInfo = Color(0xFF08243B)
        val InfoContainer = Color(0xFF1B3448)
        val OnInfoContainer = Color(0xFFD9E9F8)
    }

    internal object Light {
        val Success = Color(0xFF1F6B3A)
        val OnSuccess = Color(0xFFFFFFFF)
        val SuccessContainer = Color(0xFFD7F5E3)
        val OnSuccessContainer = Color(0xFF0C2A20)
        val Warning = Color(0xFF7A4500)
        val OnWarning = Color(0xFFFFFFFF)
        val WarningContainer = Color(0xFFFFE2B8)
        val OnWarningContainer = Color(0xFF2A1A00)
        val Info = Color(0xFF1F5F9E)
        val OnInfo = Color(0xFFFFFFFF)
        val InfoContainer = Color(0xFFD9E9F8)
        val OnInfoContainer = Color(0xFF08243B)
    }
}
