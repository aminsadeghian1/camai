package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiIconSize
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiGlass
import com.camai.core.designsystem.theme.LocalCamaiIconSize

data class CamaiNavigationItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

enum class CamaiTopBarVariant {
    Root,
    Detail,
    Modal,
}

object CamaiNavigationDefaults {
    val BottomBarHeight = 64.dp
    val BottomBarRadius = CamaiRadii.Xxxl
    val BottomBarHorizontalMargin = CamaiSpacing.Md
    val BottomBarBottomMargin = CamaiSpacing.Space12
    val RailWidth = 96.dp
    val TopBarHeight = 56.dp
    const val MaxBottomItems = 5
}

@Composable
fun CamaiBottomBar(
    items: List<CamaiNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    overContent: Boolean = true,
    enabled: Boolean = true,
) {
    require(items.size <= CamaiNavigationDefaults.MaxBottomItems) {
        "Bottom navigation supports at most ${CamaiNavigationDefaults.MaxBottomItems} items."
    }
    val colors = MaterialTheme.colorScheme
    val glass = LocalCamaiGlass.current
    val iconSize = LocalCamaiIconSize.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                horizontal = CamaiNavigationDefaults.BottomBarHorizontalMargin,
                vertical = CamaiNavigationDefaults.BottomBarBottomMargin,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(CamaiNavigationDefaults.BottomBarHeight)
                .clip(RoundedCornerShape(CamaiNavigationDefaults.BottomBarRadius))
                .background(if (overContent) glass.panelFill else colors.surfaceContainer)
                .border(
                    width = 1.dp,
                    color = if (overContent) glass.border else colors.outlineVariant,
                    shape = RoundedCornerShape(CamaiNavigationDefaults.BottomBarRadius),
                )
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val contentColor = if (selected) colors.primary else colors.onSurfaceVariant
                val interactionSource = remember(index) { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(CamaiNavigationDefaults.BottomBarHeight)
                        .clip(RoundedCornerShape(CamaiRadii.Md))
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.Tab,
                            interactionSource = interactionSource,
                            onClick = { onSelect(index) },
                        )
                        .camaiFocusRing(
                            interactionSource,
                            RoundedCornerShape(CamaiRadii.Md),
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(iconSize.default),
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CamaiNavigationRail(
    items: List<CamaiNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val iconSize = LocalCamaiIconSize.current

    Column(
        modifier = modifier
            .width(CamaiNavigationDefaults.RailWidth)
            .background(colors.surfaceContainer)
            .selectableGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
    ) {
        if (header != null) {
            Box(modifier = Modifier.padding(CamaiSpacing.Space12)) { header() }
        }
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val contentColor = if (selected) colors.primary else colors.onSurfaceVariant
            val interactionSource = remember(index) { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(CamaiRadii.Md))
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        onClick = { onSelect(index) },
                    )
                    .camaiFocusRing(
                        interactionSource,
                        RoundedCornerShape(CamaiRadii.Md),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize.default),
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun CamaiTopAppBar(
    title: String,
    variant: CamaiTopBarVariant,
    modifier: Modifier = Modifier,
    onNavigation: (() -> Unit)? = null,
    navigationContentDescription: String? = null,
    overMedia: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val iconSize = LocalCamaiIconSize.current
    val background = if (overMedia) androidx.compose.ui.graphics.Color.Transparent else colors.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(CamaiNavigationDefaults.TopBarHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onNavigation != null) {
                Box(modifier = Modifier.padding(start = CamaiSpacing.Xs)) {
                    NavigationAction(
                        variant = variant,
                        overMedia = overMedia,
                        onClick = onNavigation,
                        contentDescription = navigationContentDescription,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = CamaiSpacing.Xs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    style = if (variant == CamaiTopBarVariant.Root) {
                        MaterialTheme.typography.displaySmall
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.padding(end = CamaiSpacing.Xs),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

@Composable
private fun NavigationAction(
    variant: CamaiTopBarVariant,
    overMedia: Boolean,
    onClick: () -> Unit,
    contentDescription: String?,
) {
    val colors = MaterialTheme.colorScheme
    val glass = LocalCamaiGlass.current
    val icon = when (variant) {
        CamaiTopBarVariant.Root -> Icons.Filled.Menu
        CamaiTopBarVariant.Detail -> Icons.AutoMirrored.Filled.ArrowBack
        CamaiTopBarVariant.Modal -> Icons.Filled.Close
    }
    if (variant == CamaiTopBarVariant.Detail && overMedia) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(CamaiIconSize.Default.touchTarget)
                .clip(CircleShape)
                .background(glass.panelFill)
                .border(1.dp, glass.border, CircleShape),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.onSurface,
                modifier = Modifier.size(LocalCamaiIconSize.current.default),
            )
        }
    } else {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.onSurface,
                modifier = Modifier.size(LocalCamaiIconSize.current.default),
            )
        }
    }
}

@Composable
fun CamaiLargeTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationContentDescription: String? = null,
    onNavigation: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(
                start = CamaiSpacing.Md,
                end = CamaiSpacing.Xs,
                bottom = CamaiSpacing.Md,
            ),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onNavigation != null) {
                IconButton(onClick = onNavigation) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = navigationContentDescription,
                        tint = colors.onSurface,
                        modifier = Modifier.size(LocalCamaiIconSize.current.default),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = CamaiSpacing.Xs),
            )
        }
    }
}

@Composable
fun CamaiSelectionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerHighest)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(CamaiNavigationDefaults.TopBarHeight)
            .padding(horizontal = CamaiSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = closeContentDescription,
                tint = colors.onSurface,
                modifier = Modifier.size(LocalCamaiIconSize.current.default),
            )
        }
        Text(
            text = selectedCount.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}
