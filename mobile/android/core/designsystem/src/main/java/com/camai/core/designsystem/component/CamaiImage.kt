package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiPrimitives
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing

/**
 * Image surfaces from `DESIGN.md` §9.15: 8dp tile radius, 3:4 photo tiles and
 * 1:1 gallery tiles, a lime selection check, and tabular EXIF chips. Image
 * decoding is the caller's responsibility; containers only reserve geometry.
 */
object CamaiImageDefaults {
    val TileRadius = CamaiRadii.Sm
    val PhotoAspectRatio = 3f / 4f
    val GalleryAspectRatio = 1f
    val SelectionBadgeSize = 24.dp
    val PlaceholderIconSize = 32.dp
    val ExifChipHeight = 28.dp
    val ViewerTopBarHeight = 56.dp
    val ViewerBackground = CamaiPrimitives.Forest950
}

@Composable
fun CamaiPhotoTile(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    aspectRatio: Float = CamaiImageDefaults.PhotoAspectRatio,
    selectionContentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(CamaiImageDefaults.TileRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier
            .clickable(
                interactionSource = interactionSource,
                role = if (selectionContentDescription != null) Role.Checkbox else Role.Image,
                onClick = onClick,
            )
            .camaiFocusRing(interactionSource, shape)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(clickModifier)
            .then(
                if (selected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                },
            ),
    ) {
        content()
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(CamaiSpacing.Sm)
                    .size(CamaiImageDefaults.SelectionBadgeSize)
                    .clip(CamaiPillShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = selectionContentDescription,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun CamaiGalleryTile(
    modifier: Modifier = Modifier,
    caption: String? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    selectionContentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(modifier = modifier) {
        CamaiPhotoTile(
            selected = selected,
            onClick = onClick,
            aspectRatio = CamaiImageDefaults.GalleryAspectRatio,
            selectionContentDescription = selectionContentDescription,
            content = content,
        )
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(top = CamaiSpacing.Xs),
            )
        }
    }
}

@Composable
fun CamaiImagePlaceholder(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    aspectRatio: Float = CamaiImageDefaults.GalleryAspectRatio,
    label: String? = null,
) {
    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(CamaiImageDefaults.TileRadius))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(CamaiImageDefaults.PlaceholderIconSize),
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = CamaiSpacing.Xs),
                )
            }
        }
    }
}

@Composable
fun CamaiFullScreenViewerShell(
    closeContentDescription: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onShare: (() -> Unit)? = null,
    shareContentDescription: String? = null,
    metadata: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val chrome = Color.White
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CamaiImageDefaults.ViewerBackground),
    ) {
        content()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(CamaiImageDefaults.ViewerTopBarHeight)
                .align(Alignment.TopCenter)
                .padding(horizontal = CamaiSpacing.Xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = closeContentDescription,
                    tint = chrome,
                )
            }
            if (onShare != null) {
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = shareContentDescription,
                        tint = chrome,
                    )
                }
            }
        }
        if (metadata != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(CamaiImageDefaults.ViewerBackground.copy(alpha = 0.72f))
                    .padding(CamaiSpacing.Md),
            ) {
                metadata()
            }
        }
    }
}

data class CamaiExifChip(
    val label: String,
    val value: String,
)

@Composable
fun CamaiExifChipRow(
    items: List<CamaiExifChip>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = CamaiSpacing.Md),
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .height(CamaiImageDefaults.ExifChipHeight)
                    .clip(CamaiPillShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = CamaiSpacing.Space12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
            ) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = item.value,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
