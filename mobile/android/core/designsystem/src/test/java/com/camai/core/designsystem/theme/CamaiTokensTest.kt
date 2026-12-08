package com.camai.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.time.Duration.Companion.milliseconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CamaiTokensTest {

    @Test
    fun reducedMotion_mapsEveryBaseDurationToInstant() {
        val motion = CamaiMotionDefaults.Standard.copy(isReducedMotion = true)

        assertEquals(motion.durations.instant, motion.duration(motion.durations.fast))
        assertEquals(motion.durations.instant, motion.duration(motion.durations.standard))
        assertEquals(motion.durations.instant, motion.duration(motion.durations.medium))
        assertEquals(motion.durations.instant, motion.duration(motion.durations.slow))
    }

    @Test
    fun normalMotion_keepsBaseDuration() {
        val motion = CamaiMotionDefaults.Standard

        assertFalse(motion.isReducedMotion)
        assertEquals(120.milliseconds, motion.duration(120.milliseconds))
        assertEquals(400.milliseconds, motion.duration(400.milliseconds))
    }

    @Test
    fun motionScale_matchesApprovedTokens() {
        val durations = CamaiDurations()

        assertEquals(0, durations.instant.inWholeMilliseconds)
        assertEquals(120, durations.fast.inWholeMilliseconds)
        assertEquals(200, durations.standard.inWholeMilliseconds)
        assertEquals(300, durations.medium.inWholeMilliseconds)
        assertEquals(400, durations.slow.inWholeMilliseconds)
        assertEquals(160, durations.exit.inWholeMilliseconds)
    }

    @Test
    fun motionEasings_matchApprovedTokens() {
        val easings = CamaiEasings()
        val motion = CamaiMotionDefaults.Standard

        assertEquals(CubicBezierEasing(0.2f, 0f, 0f, 1f), easings.standard)
        assertEquals(CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f), easings.emphasized)
        assertEquals(CubicBezierEasing(0.3f, 0f, 1f, 1f), easings.accelerate)
        assertEquals(CubicBezierEasing(0f, 0f, 0f, 1f), easings.decelerate)
        assertEquals(420f, motion.sheetSpringStiffness)
        assertEquals(42f, motion.sheetSpringDamping)
    }

    @Test
    fun reducedMotion_collapsesEveryDurationToInstant() {
        val reduced = CamaiMotion(isReducedMotion = true)

        assertEquals(0, reduced.duration(reduced.durations.fast).inWholeMilliseconds)
        assertEquals(0, reduced.duration(reduced.durations.medium).inWholeMilliseconds)
        assertEquals(0, reduced.duration(reduced.durations.slow).inWholeMilliseconds)
        assertEquals(0, reduced.duration(reduced.durations.exit).inWholeMilliseconds)
    }

    @Test
    fun elevationScale_matchesApprovedTokens() {
        val elevation = CamaiElevation.Default

        assertEquals(0.dp, elevation.none)
        assertEquals(1.dp, elevation.raised)
        assertEquals(2.dp, elevation.floating)
        assertEquals(4.dp, elevation.modal)
    }

    @Test
    fun iconSizeScale_matchesApprovedTokens() {
        val iconSize = CamaiIconSize.Default

        assertEquals(16.dp, iconSize.inline)
        assertEquals(20.dp, iconSize.compact)
        assertEquals(24.dp, iconSize.default)
        assertEquals(28.dp, iconSize.cameraSecondary)
        assertEquals(32.dp, iconSize.feature)
        assertEquals(32.dp, iconSize.emptyState)
        assertEquals(48.dp, iconSize.touchTarget)
    }

    @Test
    fun glassTokens_matchDesignAuthorityAndSdkFallback() {
        val dark = CamaiGlassDefaults.Dark
        val light = CamaiGlassDefaults.Light

        assertEquals(Color(0x8C101C16), dark.fill)
        assertEquals(Color(0xC7101C16), dark.fillStrong)
        assertEquals(Color(0x24FFFFFF), dark.border)
        assertEquals(Color(0x1AFFFFFF), dark.highlight)
        assertEquals(Color(0xA6FAFBF6), light.fill)
        assertEquals(Color(0xD1FAFBF6), light.fillStrong)
        assertEquals(Color(0x1A14261B), light.border)
        assertEquals(Color(0x66FFFFFF), light.highlight)
        assertEquals(24.dp, dark.blurRadius)
        assertEquals(24.dp, light.blurRadius)

        val api30 = CamaiGlassDefaults.forSdk(30)
        val api31 = CamaiGlassDefaults.forSdk(31)
        assertFalse(api30.supportsBlur)
        assertEquals(api30.fillStrong, api30.panelFill)
        assertTrue(api31.supportsBlur)
        assertEquals(api31.fill, api31.panelFill)
    }

    @Test
    fun primitivePalette_matchesDesignAuthority() {
        assertEquals(0xFF0A1510.toInt(), CamaiPrimitives.Forest950.toArgb())
        assertEquals(0xFF101C16.toInt(), CamaiPrimitives.Forest900.toArgb())
        assertEquals(0xFF15241B.toInt(), CamaiPrimitives.Forest850.toArgb())
        assertEquals(0xFF1A2C21.toInt(), CamaiPrimitives.Forest800.toArgb())
        assertEquals(0xFF20362A.toInt(), CamaiPrimitives.Forest750.toArgb())
        assertEquals(0xFF263D2F.toInt(), CamaiPrimitives.Forest700.toArgb())
        assertEquals(0xFF2C4536.toInt(), CamaiPrimitives.Forest650.toArgb())
        assertEquals(0xFF35503F.toInt(), CamaiPrimitives.Forest600.toArgb())
        assertEquals(0xFF3F5C49.toInt(), CamaiPrimitives.Forest550.toArgb())
        assertEquals(0xFF4C6A56.toInt(), CamaiPrimitives.Forest500.toArgb())
        assertEquals(0xFF637F6B.toInt(), CamaiPrimitives.Forest400.toArgb())
        assertEquals(0xFF829B88.toInt(), CamaiPrimitives.Forest300.toArgb())
        assertEquals(0xFFA9BCAD.toInt(), CamaiPrimitives.Forest200.toArgb())
        assertEquals(0xFFC9D6CB.toInt(), CamaiPrimitives.Forest100.toArgb())
        assertEquals(0xFFE6EDE7.toInt(), CamaiPrimitives.Forest50.toArgb())

        assertEquals(0xFF5F7A63.toInt(), CamaiPrimitives.Sage600.toArgb())
        assertEquals(0xFF78956F.toInt(), CamaiPrimitives.Sage500.toArgb())
        assertEquals(0xFF8FA989.toInt(), CamaiPrimitives.Sage400.toArgb())
        assertEquals(0xFFA3B79C.toInt(), CamaiPrimitives.Sage300.toArgb())
        assertEquals(0xFFC2D1B8.toInt(), CamaiPrimitives.Sage200.toArgb())
        assertEquals(0xFFDCE6D5.toInt(), CamaiPrimitives.Sage100.toArgb())

        assertEquals(0xFF8FA36F.toInt(), CamaiPrimitives.Lime600.toArgb())
        assertEquals(0xFFA6B98A.toInt(), CamaiPrimitives.Lime500.toArgb())
        assertEquals(0xFFB0C29F.toInt(), CamaiPrimitives.Lime400.toArgb())
        assertEquals(0xFFC7D9A9.toInt(), CamaiPrimitives.Lime300.toArgb())
        assertEquals(0xFFD8E8BC.toInt(), CamaiPrimitives.Lime200.toArgb())
        assertEquals(0xFFE9F2D7.toInt(), CamaiPrimitives.Lime100.toArgb())
        assertEquals(0xFFF3F8E9.toInt(), CamaiPrimitives.Lime50.toArgb())

        assertEquals(0xFFF7F8F0.toInt(), CamaiPrimitives.Cream50.toArgb())
        assertEquals(0xFFEFF1E7.toInt(), CamaiPrimitives.Cream100.toArgb())
        assertEquals(0xFFE2E6D9.toInt(), CamaiPrimitives.Cream200.toArgb())
        assertEquals(0xFFCFD6C7.toInt(), CamaiPrimitives.Cream300.toArgb())

        assertEquals(0xFF5F7266.toInt(), CamaiPrimitives.Mist600.toArgb())
        assertEquals(0xFF6F8275.toInt(), CamaiPrimitives.Mist500.toArgb())
        assertEquals(0xFF7E9184.toInt(), CamaiPrimitives.Mist400.toArgb())
        assertEquals(0xFF9DAFA3.toInt(), CamaiPrimitives.Mist300.toArgb())
        assertEquals(0xFFBAC7BD.toInt(), CamaiPrimitives.Mist200.toArgb())
        assertEquals(0xFFD7DFD8.toInt(), CamaiPrimitives.Mist100.toArgb())

        assertEquals(0xFF6E9B86.toInt(), CamaiPrimitives.Eucalyptus400.toArgb())
        assertEquals(0xFF8FB8A4.toInt(), CamaiPrimitives.Eucalyptus300.toArgb())
        assertEquals(0xFFB7D5C6.toInt(), CamaiPrimitives.Eucalyptus200.toArgb())
        assertEquals(0xFF1B3A30.toInt(), CamaiPrimitives.Eucalyptus900.toArgb())
    }

    @Test
    fun spacingScale_matchesApprovedTokens() {
        assertEquals(2.dp, CamaiSpacing.Xxs)
        assertEquals(4.dp, CamaiSpacing.Xs)
        assertEquals(8.dp, CamaiSpacing.Sm)
        assertEquals(12.dp, CamaiSpacing.Space12)
        assertEquals(16.dp, CamaiSpacing.Md)
        assertEquals(20.dp, CamaiSpacing.Space20)
        assertEquals(24.dp, CamaiSpacing.Lg)
        assertEquals(32.dp, CamaiSpacing.Xl)
        assertEquals(40.dp, CamaiSpacing.Space40)
        assertEquals(48.dp, CamaiSpacing.Xxl)
        assertEquals(64.dp, CamaiSpacing.Space64)
        assertEquals(80.dp, CamaiSpacing.Space80)
    }

    @Test
    fun radiusScale_matchesApprovedTokens() {
        assertEquals(4.dp, CamaiRadii.Xs)
        assertEquals(8.dp, CamaiRadii.Sm)
        assertEquals(12.dp, CamaiRadii.Md)
        assertEquals(16.dp, CamaiRadii.Lg)
        assertEquals(20.dp, CamaiRadii.Xl)
        assertEquals(24.dp, CamaiRadii.Xxl)
        assertEquals(28.dp, CamaiRadii.Xxxl)
        assertEquals(32.dp, CamaiRadii.Xxxxl)
        assertEquals(999.dp, CamaiRadii.Full)
    }

    @Test
    fun m3ShapeSlots_mapToApprovedRadii() {
        assertEquals(RoundedCornerShape(CamaiRadii.Xs), CamaiShapes.extraSmall)
        assertEquals(RoundedCornerShape(CamaiRadii.Sm), CamaiShapes.small)
        assertEquals(RoundedCornerShape(CamaiRadii.Md), CamaiShapes.medium)
        assertEquals(RoundedCornerShape(CamaiRadii.Xl), CamaiShapes.large)
        assertEquals(RoundedCornerShape(CamaiRadii.Xxxl), CamaiShapes.extraLarge)
        assertEquals(RoundedCornerShape(CamaiRadii.Full), CamaiPillShape)
    }

    @Test
    fun typography_definesAllM3RolesAndExtensions() {
        val type = CamaiTypography

        assertStyle(type.displayLarge, 48f, 56f, FontWeight.Medium, -0.5f)
        assertStyle(type.displayMedium, 40f, 48f, FontWeight.Medium, -0.25f)
        assertStyle(type.displaySmall, 34f, 42f, FontWeight.Medium, -0.2f)
        assertStyle(type.headlineLarge, 30f, 38f, FontWeight.Medium, -0.1f)
        assertStyle(type.headlineMedium, 26f, 34f, FontWeight.Medium, 0f)
        assertStyle(type.headlineSmall, 22f, 30f, FontWeight.Medium, 0f)
        assertStyle(type.titleLarge, 20f, 28f, FontWeight.SemiBold, 0f)
        assertStyle(type.titleMedium, 18f, 24f, FontWeight.SemiBold, 0f)
        assertStyle(type.titleSmall, 16f, 22f, FontWeight.SemiBold, 0.1f)
        assertStyle(type.bodyLarge, 16f, 26f, FontWeight.Normal, 0.1f)
        assertStyle(type.bodyMedium, 14f, 22f, FontWeight.Normal, 0.1f)
        assertStyle(type.bodySmall, 12f, 18f, FontWeight.Normal, 0.2f)
        assertStyle(type.labelLarge, 14f, 20f, FontWeight.SemiBold, 0.1f)
        assertStyle(type.labelMedium, 12f, 16f, FontWeight.Medium, 0.2f)
        assertStyle(type.labelSmall, 11f, 14f, FontWeight.Medium, 0.3f)

        assertStyle(CamaiTypographyExtensionValues.caption, 12f, 16f, FontWeight.Normal, 0.2f)
        assertStyle(CamaiTypographyExtensionValues.overline, 11f, 16f, FontWeight.SemiBold, 1.2f)
    }

    @Test
    fun darkScheme_usesApprovedSemanticColors() {
        val scheme = CamaiDarkColorScheme

        assertEquals(0xFFC7D9A9.toInt(), scheme.primary.toArgb())
        assertEquals(0xFF0A1510.toInt(), scheme.onPrimary.toArgb())
        assertEquals(0xFFE9F2D7.toInt(), scheme.primaryContainer.toArgb())
        assertEquals(0xFF101C16.toInt(), scheme.onPrimaryContainer.toArgb())
        assertEquals(0xFFA3B79C.toInt(), scheme.secondary.toArgb())
        assertEquals(0xFF0A1510.toInt(), scheme.onSecondary.toArgb())
        assertEquals(0xFF35503F.toInt(), scheme.secondaryContainer.toArgb())
        assertEquals(0xFFEFF1E7.toInt(), scheme.onSecondaryContainer.toArgb())
        assertEquals(0xFF8FB8A4.toInt(), scheme.tertiary.toArgb())
        assertEquals(0xFF0A1F18.toInt(), scheme.onTertiary.toArgb())
        assertEquals(0xFF1B3A30.toInt(), scheme.tertiaryContainer.toArgb())
        assertEquals(0xFFB7D5C6.toInt(), scheme.onTertiaryContainer.toArgb())
        assertEquals(0xFFFF9A8F.toInt(), scheme.error.toArgb())
        assertEquals(0xFF3A0A0A.toInt(), scheme.onError.toArgb())
        assertEquals(0xFF4A1D1D.toInt(), scheme.errorContainer.toArgb())
        assertEquals(0xFFFFD9D9.toInt(), scheme.onErrorContainer.toArgb())
        assertEquals(0xFF101C16.toInt(), scheme.background.toArgb())
        assertEquals(0xFFF7F8F0.toInt(), scheme.onBackground.toArgb())
        assertEquals(0xFF101C16.toInt(), scheme.surface.toArgb())
        assertEquals(0xFFF7F8F0.toInt(), scheme.onSurface.toArgb())
        assertEquals(0xFF263D2F.toInt(), scheme.surfaceVariant.toArgb())
        assertEquals(0xFF9DAFA3.toInt(), scheme.onSurfaceVariant.toArgb())
        assertEquals(0xFFC7D9A9.toInt(), scheme.surfaceTint.toArgb())
        assertEquals(0xFFF7F8F0.toInt(), scheme.inverseSurface.toArgb())
        assertEquals(0xFF101C16.toInt(), scheme.inverseOnSurface.toArgb())
        assertEquals(0xFF6F8275.toInt(), scheme.outline.toArgb())
        assertEquals(0xFF35503F.toInt(), scheme.outlineVariant.toArgb())
        assertEquals(0x99000000.toInt(), scheme.scrim.toArgb())
        assertEquals(0xFF0A1510.toInt(), scheme.surfaceContainerLowest.toArgb())
        assertEquals(0xFF15241B.toInt(), scheme.surfaceContainerLow.toArgb())
        assertEquals(0xFF20362A.toInt(), scheme.surfaceContainer.toArgb())
        assertEquals(0xFF263D2F.toInt(), scheme.surfaceContainerHigh.toArgb())
        assertEquals(0xFF2C4536.toInt(), scheme.surfaceContainerHighest.toArgb())
        assertEquals(0xFF2C4536.toInt(), scheme.surfaceBright.toArgb())
        assertEquals(0xFF0A1510.toInt(), scheme.surfaceDim.toArgb())
    }

    @Test
    fun lightScheme_usesApprovedSemanticColors() {
        val scheme = CamaiLightColorScheme

        assertEquals(0xFF2F5233.toInt(), scheme.primary.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), scheme.onPrimary.toArgb())
        assertEquals(0xFFD7E4C2.toInt(), scheme.primaryContainer.toArgb())
        assertEquals(0xFF17301F.toInt(), scheme.onPrimaryContainer.toArgb())
        assertEquals(0xFF3F5B3A.toInt(), scheme.secondary.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), scheme.onSecondary.toArgb())
        assertEquals(0xFFDCE6D5.toInt(), scheme.secondaryContainer.toArgb())
        assertEquals(0xFF17301F.toInt(), scheme.onSecondaryContainer.toArgb())
        assertEquals(0xFF2F6152.toInt(), scheme.tertiary.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), scheme.onTertiary.toArgb())
        assertEquals(0xFFCFE8DB.toInt(), scheme.tertiaryContainer.toArgb())
        assertEquals(0xFF0A1F18.toInt(), scheme.onTertiaryContainer.toArgb())
        assertEquals(0xFFB3261E.toInt(), scheme.error.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), scheme.onError.toArgb())
        assertEquals(0xFFFFD9D9.toInt(), scheme.errorContainer.toArgb())
        assertEquals(0xFF3A0A0A.toInt(), scheme.onErrorContainer.toArgb())
        assertEquals(0xFFF2F4EC.toInt(), scheme.background.toArgb())
        assertEquals(0xFF1A2A20.toInt(), scheme.onBackground.toArgb())
        assertEquals(0xFFFAFBF6.toInt(), scheme.surface.toArgb())
        assertEquals(0xFF1A2A20.toInt(), scheme.onSurface.toArgb())
        assertEquals(0xFFE4E9DC.toInt(), scheme.surfaceVariant.toArgb())
        assertEquals(0xFF3E5347.toInt(), scheme.onSurfaceVariant.toArgb())
        assertEquals(0xFF2F5233.toInt(), scheme.surfaceTint.toArgb())
        assertEquals(0xFF101C16.toInt(), scheme.inverseSurface.toArgb())
        assertEquals(0xFFF7F8F0.toInt(), scheme.inverseOnSurface.toArgb())
        assertEquals(0xFF6B7F70.toInt(), scheme.outline.toArgb())
        assertEquals(0xFFC8D1C3.toInt(), scheme.outlineVariant.toArgb())
        assertEquals(0x99000000.toInt(), scheme.scrim.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), scheme.surfaceContainerLowest.toArgb())
        assertEquals(0xFFF7F9F2.toInt(), scheme.surfaceContainerLow.toArgb())
        assertEquals(0xFFEEF1E7.toInt(), scheme.surfaceContainer.toArgb())
        assertEquals(0xFFE4E9DC.toInt(), scheme.surfaceContainerHigh.toArgb())
        assertEquals(0xFFDAE1D2.toInt(), scheme.surfaceContainerHighest.toArgb())
        assertEquals(0xFFFAFBF6.toInt(), scheme.surfaceBright.toArgb())
        assertEquals(0xFFDAE1D2.toInt(), scheme.surfaceDim.toArgb())
    }

    @Test
    fun darkScheme_meetsContrastBaseline() {
        val scheme = CamaiDarkColorScheme

        assertContrast(scheme.onSurface, scheme.background, 16.0)
        assertContrast(scheme.onSurfaceVariant, scheme.background, 7.5)
        assertContrast(scheme.secondary, scheme.background, 8.1)
        assertContrast(scheme.tertiary, scheme.background, 7.9)
        assertContrast(scheme.error, scheme.background, 8.5)
        assertContrast(scheme.onPrimary, scheme.primary, 12.3)
        assertContrast(scheme.onPrimaryContainer, scheme.primaryContainer, 15.1)
        assertContrast(scheme.onSecondaryContainer, scheme.secondaryContainer, 7.7)
        assertContrast(scheme.onTertiaryContainer, scheme.tertiaryContainer, 7.8)
        assertContrast(scheme.onErrorContainer, scheme.errorContainer, 10.8)
    }

    @Test
    fun lightScheme_meetsContrastBaseline() {
        val scheme = CamaiLightColorScheme

        assertContrast(scheme.onSurface, scheme.background, 13.5)
        assertContrast(scheme.onSurfaceVariant, scheme.surfaceVariant, 6.7)
        assertContrast(scheme.primary, scheme.background, 7.9)
        assertContrast(scheme.secondary, scheme.background, 6.8)
        assertContrast(scheme.tertiary, scheme.background, 6.4)
        assertContrast(scheme.onPrimary, scheme.primary, 8.8)
        assertContrast(scheme.onPrimaryContainer, scheme.primaryContainer, 10.6)
        assertContrast(scheme.onTertiaryContainer, scheme.tertiaryContainer, 13.2)
    }

    @Test
    fun statusPrimitives_matchDesignAuthority() {
        assertEquals(0xFF9AD6A0.toInt(), CamaiStatusPrimitives.Dark.Success.toArgb())
        assertEquals(0xFF0A2417.toInt(), CamaiStatusPrimitives.Dark.OnSuccess.toArgb())
        assertEquals(0xFF173A26.toInt(), CamaiStatusPrimitives.Dark.SuccessContainer.toArgb())
        assertEquals(0xFFB8F0D4.toInt(), CamaiStatusPrimitives.Dark.OnSuccessContainer.toArgb())
        assertEquals(0xFFF2C46B.toInt(), CamaiStatusPrimitives.Dark.Warning.toArgb())
        assertEquals(0xFF2A1A00.toInt(), CamaiStatusPrimitives.Dark.OnWarning.toArgb())
        assertEquals(0xFF4A3315.toInt(), CamaiStatusPrimitives.Dark.WarningContainer.toArgb())
        assertEquals(0xFFFFE7C2.toInt(), CamaiStatusPrimitives.Dark.OnWarningContainer.toArgb())
        assertEquals(0xFF9CC4E4.toInt(), CamaiStatusPrimitives.Dark.Info.toArgb())
        assertEquals(0xFF08243B.toInt(), CamaiStatusPrimitives.Dark.OnInfo.toArgb())
        assertEquals(0xFF1B3448.toInt(), CamaiStatusPrimitives.Dark.InfoContainer.toArgb())
        assertEquals(0xFFD9E9F8.toInt(), CamaiStatusPrimitives.Dark.OnInfoContainer.toArgb())

        assertEquals(0xFF1F6B3A.toInt(), CamaiStatusPrimitives.Light.Success.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), CamaiStatusPrimitives.Light.OnSuccess.toArgb())
        assertEquals(0xFFD7F5E3.toInt(), CamaiStatusPrimitives.Light.SuccessContainer.toArgb())
        assertEquals(0xFF0C2A20.toInt(), CamaiStatusPrimitives.Light.OnSuccessContainer.toArgb())
        assertEquals(0xFF7A4500.toInt(), CamaiStatusPrimitives.Light.Warning.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), CamaiStatusPrimitives.Light.OnWarning.toArgb())
        assertEquals(0xFFFFE2B8.toInt(), CamaiStatusPrimitives.Light.WarningContainer.toArgb())
        assertEquals(0xFF2A1A00.toInt(), CamaiStatusPrimitives.Light.OnWarningContainer.toArgb())
        assertEquals(0xFF1F5F9E.toInt(), CamaiStatusPrimitives.Light.Info.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), CamaiStatusPrimitives.Light.OnInfo.toArgb())
        assertEquals(0xFFD9E9F8.toInt(), CamaiStatusPrimitives.Light.InfoContainer.toArgb())
        assertEquals(0xFF08243B.toInt(), CamaiStatusPrimitives.Light.OnInfoContainer.toArgb())
    }

    @Test
    fun extendedColors_matchDesignAuthority() {
        val dark = CamaiDarkExtendedColors
        val light = CamaiLightExtendedColors

        assertEquals(0xFF9AD6A0.toInt(), dark.success.toArgb())
        assertEquals(0xFF0A2417.toInt(), dark.onSuccess.toArgb())
        assertEquals(0xFF173A26.toInt(), dark.successContainer.toArgb())
        assertEquals(0xFFB8F0D4.toInt(), dark.onSuccessContainer.toArgb())
        assertEquals(0xFFF2C46B.toInt(), dark.warning.toArgb())
        assertEquals(0xFF2A1A00.toInt(), dark.onWarning.toArgb())
        assertEquals(0xFF4A3315.toInt(), dark.warningContainer.toArgb())
        assertEquals(0xFFFFE7C2.toInt(), dark.onWarningContainer.toArgb())
        assertEquals(0xFF9CC4E4.toInt(), dark.info.toArgb())
        assertEquals(0xFF08243B.toInt(), dark.onInfo.toArgb())
        assertEquals(0xFF1B3448.toInt(), dark.infoContainer.toArgb())
        assertEquals(0xFFD9E9F8.toInt(), dark.onInfoContainer.toArgb())

        assertEquals(0xFF1F6B3A.toInt(), light.success.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), light.onSuccess.toArgb())
        assertEquals(0xFFD7F5E3.toInt(), light.successContainer.toArgb())
        assertEquals(0xFF0C2A20.toInt(), light.onSuccessContainer.toArgb())
        assertEquals(0xFF7A4500.toInt(), light.warning.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), light.onWarning.toArgb())
        assertEquals(0xFFFFE2B8.toInt(), light.warningContainer.toArgb())
        assertEquals(0xFF2A1A00.toInt(), light.onWarningContainer.toArgb())
        assertEquals(0xFF1F5F9E.toInt(), light.info.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), light.onInfo.toArgb())
        assertEquals(0xFFD9E9F8.toInt(), light.infoContainer.toArgb())
        assertEquals(0xFF08243B.toInt(), light.onInfoContainer.toArgb())
    }

    @Test
    fun extendedColors_exposeAllTwelveRolesInBothSchemes() {
        val dark = CamaiDarkExtendedColors
        val light = CamaiLightExtendedColors

        assertContrast(dark.success, CamaiDarkColorScheme.background, 9.2)
        assertContrast(dark.warning, CamaiDarkColorScheme.background, 9.5)
        assertContrast(dark.info, CamaiDarkColorScheme.background, 8.2)
        assertContrast(light.success, CamaiLightColorScheme.background, 5.1)
        assertContrast(light.warning, CamaiLightColorScheme.background, 7.0)
        assertContrast(light.info, CamaiLightColorScheme.background, 5.9)
        assertContrast(dark.onSuccessContainer, dark.successContainer, 9.8)
        assertContrast(light.onInfoContainer, light.infoContainer, 12.7)
        assertTrue(dark.success != light.success)
    }

    private fun assertStyle(
        style: androidx.compose.ui.text.TextStyle,
        size: Float,
        lineHeight: Float,
        weight: FontWeight,
        letterSpacing: Float,
    ) {
        assertEquals(size, style.fontSize.value, 0.001f)
        assertEquals(lineHeight, style.lineHeight.value, 0.001f)
        assertEquals(weight, style.fontWeight)
        assertEquals(letterSpacing, style.letterSpacing.value, 0.001f)
    }

    private fun assertContrast(foreground: Color, background: Color, minimum: Double) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(
            "Expected contrast >= $minimum but was $ratio for $foreground on $background",
            ratio >= minimum,
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val firstLuminance = relativeLuminance(first)
        val secondLuminance = relativeLuminance(second)
        return (max(firstLuminance, secondLuminance) + 0.05) /
            (min(firstLuminance, secondLuminance) + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val normalized = value.toDouble()
            return if (normalized <= 0.04045) {
                normalized / 12.92
            } else {
                ((normalized + 0.055) / 1.055).pow(2.4)
            }
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }
}
