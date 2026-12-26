package com.openmausbot.companion.ui.kit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.openmausbot.companion.ui.skinTokens

internal val DIALOG_SHAPE = RoundedCornerShape(18.dp)
private val MENU_SHAPE = RoundedCornerShape(12.dp)
private val SHEET_SHAPE = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

@Composable
internal fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
) = androidx.compose.material3.AlertDialog(
    onDismissRequest = onDismissRequest,
    confirmButton = {
        CompositionLocalProvider(LocalButtonRole provides ButtonRole.CONFIRM, content = confirmButton)
    },
    modifier = modifier.border(0.5.dp, skinTokens.hairline, DIALOG_SHAPE),
    dismissButton = dismissButton?.let { button ->
        { CompositionLocalProvider(LocalButtonRole provides ButtonRole.DISMISS, content = button) }
    },
    title = title?.let { heading ->
        { ProvideTextStyle(MaterialTheme.typography.titleMedium, heading) }
    },
    text = text?.let { body ->
        {
            CompositionLocalProvider(LocalButtonRole provides ButtonRole.PLAIN) {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium, body)
            }
        }
    },
    shape = DIALOG_SHAPE,
    containerColor = skinTokens.menu,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    tonalElevation = 0.dp,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    content: @Composable ColumnScope.() -> Unit,
) = androidx.compose.material3.ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    sheetState = sheetState,
    shape = SHEET_SHAPE,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    tonalElevation = 0.dp,
    scrimColor = Color.Black.copy(alpha = 0.5f),
    dragHandle = {
        Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), CircleShape),
            )
        }
    },
    content = content,
)

@Composable
internal fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) = androidx.compose.material3.DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    shape = MENU_SHAPE,
    containerColor = skinTokens.menu,
    tonalElevation = 0.dp,
    shadowElevation = 12.dp,
    border = BorderStroke(0.5.dp, skinTokens.hairline),
) {
    Column(content = content)
}

@Composable
internal fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
) = androidx.compose.material3.DropdownMenuItem(
    text = { ProvideTextStyle(MaterialTheme.typography.bodyMedium, text) },
    onClick = onClick,
    modifier = modifier.padding(horizontal = 6.dp).clip(RoundedCornerShape(8.dp)),
    leadingIcon = leadingIcon?.let { icon ->
        { Box(Modifier.size(18.dp), propagateMinConstraints = true) { icon() } }
    },
    enabled = enabled,
    colors = MenuDefaults.itemColors(
        textColor = MaterialTheme.colorScheme.onSurface,
        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledTextColor = skinTokens.tertiaryInk.copy(alpha = 0.6f),
        disabledLeadingIconColor = skinTokens.tertiaryInk.copy(alpha = 0.6f),
    ),
    contentPadding = PaddingValues(horizontal = 10.dp),
)
