package com.openmausbot.companion.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openmausbot.companion.ui.skinTokens
import androidx.compose.foundation.layout.widthIn

private val ROW_INSET = 16.dp

private val VALUE_MAX_WIDTH = 200.dp

@Composable
internal fun GroupTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
internal fun GroupNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = ROW_INSET),
    )
}

@Composable
internal fun RowGroup(title: String?, note: String? = null, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        title?.let { GroupTitle(it, Modifier.padding(horizontal = ROW_INSET)) }
        RowCard(content)
        note?.let { GroupNote(it) }
    }
}

@Composable
internal fun RowCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CARD_SHAPE)
            .background(skinTokens.edge.compositeOver(skinTokens.menu))
            .border(0.5.dp, skinTokens.edge, CARD_SHAPE),
        verticalArrangement = Arrangement.spacedBy(0.5.dp),
    ) { content() }
}

@Composable
internal fun Modifier.rowGround(): Modifier = fillMaxWidth().background(skinTokens.menu)

@Composable
internal fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    icon: Painter? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    opens: Boolean = false,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val ink: Color = when {
        !enabled -> skinTokens.tertiaryInk
        destructive -> scheme.error
        else -> scheme.onSurface
    }
    Row(
        modifier = modifier
            .rowGround()
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.clickable(
                        enabled = enabled,
                        onClickLabel = onClickLabel,
                        role = Role.Button,
                        onClick = onClick,
                    )
                },
            )
            .heightIn(min = 52.dp)
            .padding(horizontal = ROW_INSET, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let {
            Icon(it, contentDescription = null, tint = if (destructive) ink else scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, fontSize = 15.sp, color = ink, textAlign = TextAlign.Start)
            subtitle?.let { Text(text = it, fontSize = 13.sp, color = scheme.onSurfaceVariant) }
        }
        value?.let {
            Text(
                text = it,
                fontSize = 14.sp,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(max = VALUE_MAX_WIDTH),
            )
        }
        trailing?.invoke(this)
        if (opens) Chevron()
    }
}

@Composable
internal fun Chevron(modifier: Modifier = Modifier) {
    Box(modifier) {
        Icon(
            imageVector = Lucide.ChevronRight,
            contentDescription = null,
            tint = skinTokens.tertiaryInk,
            modifier = Modifier.size(16.dp),
        )
    }
}
