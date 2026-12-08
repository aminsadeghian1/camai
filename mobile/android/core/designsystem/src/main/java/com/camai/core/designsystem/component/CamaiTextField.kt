package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.R
import com.camai.core.designsystem.theme.CamaiIconSize
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiShapes
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiIconSize

/**
 * Fixed metrics from `DESIGN.md` §9.3 and §9.8. Kept public so callers and
 * tests can reason about layout without duplicating literals.
 */
object CamaiTextFieldDefaults {
    val Height = 52.dp
    val SearchHeight = 48.dp
    val Radius = CamaiRadii.Lg
    val RestingBorder = 1.dp
    val FocusBorder = 1.5.dp
    val HorizontalPadding = CamaiSpacing.Md
    val VerticalPadding = 14.dp
}

@Composable
fun CamaiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 6,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val hasError = errorText != null
    val colors = MaterialTheme.colorScheme
    val iconSize = LocalCamaiIconSize.current

    val borderColor = when {
        hasError -> colors.error
        focused -> colors.primary
        else -> colors.outlineVariant
    }
    val borderWidth = if (focused || hasError) {
        CamaiTextFieldDefaults.FocusBorder
    } else {
        CamaiTextFieldDefaults.RestingBorder
    }
    val containerColor = if (enabled) colors.surfaceContainerHigh else colors.surfaceContainerLow
    val textColor = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.6f)
    val labelColor = if (hasError) colors.error else colors.onSurfaceVariant
    val supportingColor = if (hasError) colors.error else colors.onSurfaceVariant

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
        Spacer(modifier = Modifier.height(CamaiSpacing.Xs))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = CamaiTextFieldDefaults.Height)
                .clip(RoundedCornerShape(CamaiTextFieldDefaults.Radius))
                .background(containerColor)
                .border(width = borderWidth, color = borderColor, shape = RoundedCornerShape(CamaiTextFieldDefaults.Radius))
                .semantics { if (errorText != null) error(errorText) },
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
            cursorBrush = SolidColor(colors.primary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = CamaiTextFieldDefaults.HorizontalPadding,
                            vertical = CamaiTextFieldDefaults.VerticalPadding,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(iconSize.compact),
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                    if (trailingContent != null) {
                        trailingContent()
                    }
                }
            },
        )
        val supporting = errorText ?: helperText
        if (supporting != null) {
            Spacer(modifier = Modifier.height(CamaiSpacing.Xs))
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = supportingColor,
            )
        }
    }
}

@Composable
fun CamaiPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    CamaiTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingContent = {
            TextButton(onClick = { visible = !visible }) {
                Text(
                    text = stringResource(
                        if (visible) R.string.camai_password_hide else R.string.camai_password_show,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        },
    )
}

@Composable
fun CamaiSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val iconSize = LocalCamaiIconSize.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(CamaiTextFieldDefaults.SearchHeight)
            .clip(CamaiPillShape)
            .background(colors.surfaceContainerHigh)
            .border(
                width = if (focused) CamaiTextFieldDefaults.FocusBorder else CamaiTextFieldDefaults.RestingBorder,
                color = if (focused) colors.primary else colors.outlineVariant,
                shape = CamaiPillShape,
            ),
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CamaiTextFieldDefaults.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(iconSize.compact),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    innerTextField()
                }
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.camai_search_clear),
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(iconSize.compact),
                        )
                    }
                }
            }
        },
    )
}
