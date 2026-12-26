package com.openmausbot.companion.ui.kit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.openmausbot.companion.ui.skinTokens

internal enum class ButtonRole { PLAIN, CONFIRM, DISMISS }

internal val LocalButtonRole = compositionLocalOf { ButtonRole.PLAIN }

private val PILL_PADDING = PaddingValues(horizontal = 18.dp, vertical = 9.dp)
private val PLAIN_PADDING = PaddingValues(horizontal = 14.dp, vertical = 9.dp)

@Composable
private fun pill(fill: Color, ink: Color): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = fill,
    contentColor = ink,
    disabledContainerColor = skinTokens.control,
    disabledContentColor = skinTokens.tertiaryInk.copy(alpha = 0.6f),
)

@Composable
internal fun primaryButtonColors(): ButtonColors = pill(skinTokens.primaryFill, skinTokens.primaryInk)

@Composable
internal fun quietButtonColors(): ButtonColors = pill(skinTokens.control, MaterialTheme.colorScheme.onSurface)

@Composable
internal fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = primaryButtonColors(),
    contentPadding: PaddingValues = PILL_PADDING,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.Button(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = CircleShape,
    colors = colors,
    elevation = null,
    contentPadding = contentPadding,
    content = content,
)

@Composable
internal fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = Button(onClick = onClick, modifier = modifier, enabled = enabled, colors = quietButtonColors(), content = content)

@Composable
internal fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val role = LocalButtonRole.current
    val colors = when (role) {
        ButtonRole.CONFIRM -> if (destructive) pill(scheme.error, skinTokens.dangerInk) else primaryButtonColors()
        ButtonRole.DISMISS -> quietButtonColors()
        ButtonRole.PLAIN -> ButtonDefaults.textButtonColors(
            contentColor = if (destructive) scheme.error else scheme.onSurface,
            disabledContentColor = skinTokens.tertiaryInk.copy(alpha = 0.6f),
        )
    }
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        colors = colors,
        contentPadding = if (role == ButtonRole.PLAIN) PLAIN_PADDING else PILL_PADDING,
        content = content,
    )
}

@Composable
internal fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = androidx.compose.material3.FilterChip(
    selected = selected,
    onClick = onClick,
    label = label,
    modifier = modifier,
    enabled = enabled,
    shape = CircleShape,
    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
        containerColor = Color.Transparent,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = skinTokens.primaryFill,
        selectedLabelColor = skinTokens.primaryInk,
    ),
    border = if (selected) null else BorderStroke(1.dp, skinTokens.hairline),
)

@Composable
internal fun AssistChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = CircleShape,
) = androidx.compose.material3.AssistChip(
    onClick = onClick,
    label = label,
    modifier = modifier,
    leadingIcon = leadingIcon,
    shape = shape,
    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        labelColor = MaterialTheme.colorScheme.onSurface,
        leadingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ),
    border = BorderStroke(0.5.dp, skinTokens.hairline),
)
