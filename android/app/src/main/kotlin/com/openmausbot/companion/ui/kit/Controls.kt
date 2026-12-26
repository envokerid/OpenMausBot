package com.openmausbot.companion.ui.kit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton as MaterialSegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRowScope
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.openmausbot.companion.ui.skinTokens
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon

@Composable
internal fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = androidx.compose.material3.Switch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier.scale(0.84f),
    enabled = enabled,
    // Material shrinks the knob of an off switch unless something sits inside it.
    thumbContent = { Spacer(Modifier.size(SwitchDefaults.IconSize)) },
    colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
        uncheckedBorderColor = Color.Transparent,
    ),
)

@Composable
internal fun RadioButton(
    selected: Boolean,
    onClick: Nothing?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val fade = if (enabled) 1f else 0.4f
    Box(
        modifier = modifier
            .size(20.dp)
            .then(
                if (selected) {
                    Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = fade), CircleShape)
                } else {
                    Modifier.border(1.5.dp, skinTokens.tertiaryInk.copy(alpha = 0.6f * fade), CircleShape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.onPrimary, CircleShape))
    }
}

@Composable
internal fun MenuChevron(expanded: Boolean) = Icon(
    imageVector = if (expanded) Lucide.ChevronUp else Lucide.ChevronDown,
    contentDescription = null,
    modifier = Modifier.padding(end = 10.dp).size(16.dp),
)

@Composable
internal fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 0.5.dp,
    color: Color = skinTokens.edge,
) = androidx.compose.material3.HorizontalDivider(modifier, thickness, color)

@Composable
internal fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    strokeWidth: Dp = 2.dp,
) = androidx.compose.material3.CircularProgressIndicator(
    modifier = modifier,
    color = color,
    strokeWidth = strokeWidth,
    trackColor = Color.Transparent,
)

@Composable
internal fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    androidx.compose.material3.Card(
        modifier = modifier,
        shape = CARD_SHAPE,
        colors = CardDefaults.cardColors(
            containerColor = skinTokens.menu,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(0.5.dp, skinTokens.edge),
        content = content,
    )

internal val CARD_SHAPE: Shape = RoundedCornerShape(14.dp)

@Composable
internal fun Modifier.cardGround(): Modifier =
    background(skinTokens.menu, CARD_SHAPE).border(0.5.dp, skinTokens.edge, CARD_SHAPE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val ink = MaterialTheme.colorScheme.onSurface
    val colors = SliderDefaults.colors(
        thumbColor = ink,
        activeTrackColor = ink,
        inactiveTrackColor = ink.copy(alpha = 0.2f),
        disabledThumbColor = ink.copy(alpha = 0.4f),
        disabledActiveTrackColor = ink.copy(alpha = 0.4f),
        disabledInactiveTrackColor = ink.copy(alpha = 0.12f),
    )
    androidx.compose.material3.Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        interactionSource = interactions,
        colors = colors,
        thumb = {
            Box(Modifier.size(14.dp).background(ink.copy(alpha = if (enabled) 1f else 0.4f), CircleShape))
        },
        track = { state ->
            SliderDefaults.Track(
                sliderState = state,
                modifier = Modifier.height(4.dp),
                enabled = enabled,
                colors = colors,
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp,
            )
        },
    )
}

@Composable
internal fun SingleChoiceSegmentedButtonRowScope.SegmentedButton(
    selected: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    label: @Composable () -> Unit,
) = MaterialSegmentedButton(
    selected = selected,
    onClick = onClick,
    shape = shape,
    colors = SegmentedButtonDefaults.colors(
        activeContainerColor = skinTokens.control,
        activeContentColor = MaterialTheme.colorScheme.onSurface,
        activeBorderColor = skinTokens.hairline,
        inactiveContainerColor = Color.Transparent,
        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        inactiveBorderColor = skinTokens.hairline,
    ),
    icon = {},
    label = label,
)
