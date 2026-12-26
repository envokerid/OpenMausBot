package com.openmausbot.companion.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openmausbot.companion.ui.skinTokens

private val FIELD_SHAPE = RoundedCornerShape(10.dp)

@Composable
internal fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = FIELD_SHAPE,
) {
    val scheme = MaterialTheme.colorScheme
    val quiet = skinTokens.tertiaryInk
    val ink = if (enabled) scheme.onSurface else quiet
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val edge = when {
        isError -> scheme.error
        focused && !readOnly -> scheme.primary
        else -> skinTokens.hairline
    }
    val invalid = stringResource(androidx.compose.ui.R.string.default_error_message)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .then(if (isError) Modifier.semantics { error(invalid) } else Modifier)
            .defaultMinSize(minWidth = 200.dp),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = ink),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactions,
        cursorBrush = SolidColor(if (isError) scheme.error else scheme.primary),
        decorationBox = { inner ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                label?.let {
                    Quiet(scheme.onSurfaceVariant, MaterialTheme.typography.labelMedium, it)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(skinTokens.inset, shape)
                        .border(if (focused && !readOnly) 1.5.dp else 1.dp, edge, shape)
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(start = 14.dp, end = if (trailingIcon == null) 14.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f).padding(vertical = 11.dp)) {
                        if (value.isEmpty()) {
                            placeholder?.let {
                                val aligned = textStyle.textAlign == TextAlign.Center
                                Box(
                                    modifier = if (aligned) Modifier.fillMaxWidth() else Modifier,
                                    contentAlignment = if (aligned) Alignment.Center else Alignment.TopStart,
                                ) { Quiet(quiet, textStyle, it) }
                            }
                        }
                        inner()
                    }
                    suffix?.let { Quiet(scheme.onSurfaceVariant, textStyle, it) }
                    trailingIcon?.let { Quiet(scheme.onSurfaceVariant, LocalTextStyle.current, it) }
                }
                supportingText?.let {
                    Quiet(if (isError) scheme.error else quiet, MaterialTheme.typography.bodySmall, it)
                }
            }
        },
    )
}

@Composable
private fun Quiet(color: Color, style: TextStyle, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides color) {
        ProvideTextStyle(style.copy(color = color), content)
    }
}
