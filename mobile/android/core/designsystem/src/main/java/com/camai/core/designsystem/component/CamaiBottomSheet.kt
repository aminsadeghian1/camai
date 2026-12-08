package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiGlass

object CamaiBottomSheetDefaults {
    val TopRadius = CamaiRadii.Xxxxl
    val HorizontalPadding = CamaiSpacing.Lg
    val BottomPadding = CamaiSpacing.Space20
    val HandleWidth = 32.dp
    val HandleHeight = 4.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CamaiBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    overMedia: Boolean = false,
    primaryAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val glass = LocalCamaiGlass.current
    val shape = RoundedCornerShape(
        topStart = CamaiBottomSheetDefaults.TopRadius,
        topEnd = CamaiBottomSheetDefaults.TopRadius,
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = shape,
        containerColor = if (overMedia) glass.fillStrong else MaterialTheme.colorScheme.surfaceContainerHighest,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = CamaiSpacing.Sm, bottom = CamaiSpacing.Xs),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            width = CamaiBottomSheetDefaults.HandleWidth,
                            height = CamaiBottomSheetDefaults.HandleHeight,
                        )
                        .background(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(CamaiBottomSheetDefaults.HandleHeight),
                        ),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = CamaiBottomSheetDefaults.HorizontalPadding,
                    end = CamaiBottomSheetDefaults.HorizontalPadding,
                    bottom = CamaiBottomSheetDefaults.BottomPadding,
                )
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Space12),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
            if (primaryAction != null) {
                primaryAction()
            }
        }
    }
}
