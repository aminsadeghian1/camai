package com.camai.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing

object CamaiSelectionDefaults {
    val ChipHeight = 36.dp
    val ChipHorizontalPadding = CamaiSpacing.Space12
    val SegmentedHeight = 40.dp
    val SegmentedRadius = CamaiRadii.Md
    val TabUnderline = 2.dp
}

@Composable
fun CamaiChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        animationSpec = tween(durationMillis = 120),
        label = "chipContainer",
    )
    val contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(CamaiPillShape)
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                onValueChange = { onClick() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(CamaiSelectionDefaults.ChipHeight)
                .clip(CamaiPillShape)
                .background(container)
                .camaiFocusRing(interactionSource, CamaiPillShape)
                .padding(horizontal = CamaiSelectionDefaults.ChipHorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
            )
        }
    }
}

@Composable
fun CamaiSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    require(options.size in 2..4) { "A segmented control supports 2 to 4 options." }
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(CamaiSelectionDefaults.SegmentedRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(CamaiSelectionDefaults.SegmentedHeight)
                .clip(shape)
                .background(colors.surfaceContainerHigh)
                .padding(CamaiSpacing.Xs)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val container by animateColorAsState(
                    targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                    animationSpec = tween(durationMillis = 120),
                    label = "segmentContainer",
                )
                val interactionSource = remember(index) { MutableInteractionSource() }
                val segmentShape = RoundedCornerShape(
                    CamaiSelectionDefaults.SegmentedRadius - CamaiSpacing.Xs,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(CamaiSelectionDefaults.SegmentedHeight - CamaiSpacing.Xs * 2)
                        .clip(segmentShape)
                        .background(container)
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            interactionSource = interactionSource,
                            onClick = { onSelect(index) },
                        )
                        .camaiFocusRing(interactionSource, segmentShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun CamaiTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            val interactionSource = remember(index) { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(CamaiRadii.Sm))
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        onClick = { onSelect(index) },
                    )
                    .camaiFocusRing(
                        interactionSource,
                        RoundedCornerShape(CamaiRadii.Sm),
                    )
                    .padding(vertical = CamaiSpacing.Space12),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
            ) {
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) colors.primary else colors.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CamaiSelectionDefaults.TabUnderline)
                        .background(if (selected) colors.primary else androidx.compose.ui.graphics.Color.Transparent),
                )
            }
        }
    }
}
