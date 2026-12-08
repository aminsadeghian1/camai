package com.camai.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CamaiExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
)

internal val CamaiDarkExtendedColors = CamaiExtendedColors(
    success = CamaiStatusPrimitives.Dark.Success,
    onSuccess = CamaiStatusPrimitives.Dark.OnSuccess,
    successContainer = CamaiStatusPrimitives.Dark.SuccessContainer,
    onSuccessContainer = CamaiStatusPrimitives.Dark.OnSuccessContainer,
    warning = CamaiStatusPrimitives.Dark.Warning,
    onWarning = CamaiStatusPrimitives.Dark.OnWarning,
    warningContainer = CamaiStatusPrimitives.Dark.WarningContainer,
    onWarningContainer = CamaiStatusPrimitives.Dark.OnWarningContainer,
    info = CamaiStatusPrimitives.Dark.Info,
    onInfo = CamaiStatusPrimitives.Dark.OnInfo,
    infoContainer = CamaiStatusPrimitives.Dark.InfoContainer,
    onInfoContainer = CamaiStatusPrimitives.Dark.OnInfoContainer,
)

internal val CamaiLightExtendedColors = CamaiExtendedColors(
    success = CamaiStatusPrimitives.Light.Success,
    onSuccess = CamaiStatusPrimitives.Light.OnSuccess,
    successContainer = CamaiStatusPrimitives.Light.SuccessContainer,
    onSuccessContainer = CamaiStatusPrimitives.Light.OnSuccessContainer,
    warning = CamaiStatusPrimitives.Light.Warning,
    onWarning = CamaiStatusPrimitives.Light.OnWarning,
    warningContainer = CamaiStatusPrimitives.Light.WarningContainer,
    onWarningContainer = CamaiStatusPrimitives.Light.OnWarningContainer,
    info = CamaiStatusPrimitives.Light.Info,
    onInfo = CamaiStatusPrimitives.Light.OnInfo,
    infoContainer = CamaiStatusPrimitives.Light.InfoContainer,
    onInfoContainer = CamaiStatusPrimitives.Light.OnInfoContainer,
)

val LocalCamaiExtendedColors: ProvidableCompositionLocal<CamaiExtendedColors> =
    staticCompositionLocalOf {
        error(
            "CamaiExtendedColors is not provided. " +
                "Wrap the content in CamaiTheme before reading this local.",
        )
    }
