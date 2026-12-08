package com.camai.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * Layer 1 of the CAMAI token architecture: raw Evergreen values.
 *
 * The three layers are:
 *
 * 1. **Primitive tokens** — raw values in this object. `internal` to
 *    `:core:designsystem`; a composable or feature module must never read them
 *    directly.
 * 2. **Semantic tokens** — Material 3 roles ([CamaiDarkColorScheme],
 *    [CamaiLightColorScheme]) and CAMAI extended roles
 *    ([CamaiExtendedColors]), consumed through `MaterialTheme.colorScheme` and
 *    [LocalCamaiExtendedColors].
 * 3. **Component tokens** — private values owned by a single reusable
 *    component in this module.
 *
 * Feature modules define no colour values. Values and usage rules come from
 * `DESIGN.md` §3.2.
 */
internal object CamaiPrimitives {

    // Forest — deep green neutral
    val Forest950 = Color(0xFF0A1510)
    val Forest900 = Color(0xFF101C16)
    val Forest850 = Color(0xFF15241B)
    val Forest800 = Color(0xFF1A2C21)
    val Forest750 = Color(0xFF20362A)
    val Forest700 = Color(0xFF263D2F)
    val Forest650 = Color(0xFF2C4536)
    val Forest600 = Color(0xFF35503F)
    val Forest550 = Color(0xFF3F5C49)
    val Forest500 = Color(0xFF4C6A56)
    val Forest400 = Color(0xFF637F6B)
    val Forest300 = Color(0xFF829B88)
    val Forest200 = Color(0xFFA9BCAD)
    val Forest100 = Color(0xFFC9D6CB)
    val Forest50 = Color(0xFFE6EDE7)

    // Sage — desaturated green accent
    val Sage600 = Color(0xFF5F7A63)
    val Sage500 = Color(0xFF78956F)
    val Sage400 = Color(0xFF8FA989)
    val Sage300 = Color(0xFFA3B79C)
    val Sage200 = Color(0xFFC2D1B8)
    val Sage100 = Color(0xFFDCE6D5)

    // Lime — primary action accent
    val Lime600 = Color(0xFF8FA36F)
    val Lime500 = Color(0xFFA6B98A)
    val Lime400 = Color(0xFFB0C29F)
    val Lime300 = Color(0xFFC7D9A9)
    val Lime200 = Color(0xFFD8E8BC)
    val Lime100 = Color(0xFFE9F2D7)
    val Lime50 = Color(0xFFF3F8E9)

    // Cream — warm light neutral
    val Cream50 = Color(0xFFF7F8F0)
    val Cream100 = Color(0xFFEFF1E7)
    val Cream200 = Color(0xFFE2E6D9)
    val Cream300 = Color(0xFFCFD6C7)

    // Mist — cool green-gray neutral
    val Mist600 = Color(0xFF5F7266)
    val Mist500 = Color(0xFF6F8275)
    val Mist400 = Color(0xFF7E9184)
    val Mist300 = Color(0xFF9DAFA3)
    val Mist200 = Color(0xFFBAC7BD)
    val Mist100 = Color(0xFFD7DFD8)

    // Eucalyptus — tertiary guidance accent
    val Eucalyptus400 = Color(0xFF6E9B86)
    val Eucalyptus300 = Color(0xFF8FB8A4)
    val Eucalyptus200 = Color(0xFFB7D5C6)
    val Eucalyptus900 = Color(0xFF1B3A30)
}
