package com.camai.android.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.camai.core.designsystem.icon.CamaiIcons

fun CamaiDestination.navigationIcon(): ImageVector = when (this) {
    CamaiDestination.Home -> Icons.Filled.Home
    CamaiDestination.Learning -> Icons.AutoMirrored.Filled.List
    CamaiDestination.SmartCamera -> CamaiIcons.Camera
    CamaiDestination.Practice -> Icons.Filled.CheckCircle
    CamaiDestination.Profile -> Icons.Filled.Person
    else -> Icons.Filled.MoreVert
}
