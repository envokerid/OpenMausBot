package com.openmausbot.companion.ui

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.openmausbot.companion.R

/** CSS's eight-digit form is RRGGBBAA; Compose expects the alpha first. */
internal fun cssHexToArgb(hex: String): Long {
    require(hex.length == 6 || hex.length == 8) { "Expected RRGGBB or RRGGBBAA: $hex" }
    return if (hex.length == 6) {
        "FF$hex".toLong(16)
    } else {
        (hex.takeLast(2) + hex.dropLast(2)).toLong(16)
    }
}

private fun String.color(): Color = Color(cssHexToArgb(this))

@Immutable
internal data class SkinTokens(
    val menu: Color,
    val control: Color,
    val inset: Color,
    val hairline: Color,
    val edge: Color,
    val tertiaryInk: Color,
    val accentText: Color,
    val warning: Color,
    val primaryFill: Color,
    val primaryInk: Color,
    val dangerInk: Color,
    val isDark: Boolean,
)

private fun AppearanceSkin.tokens() = colors.let { palette ->
    val ink = palette.ink.color()
    SkinTokens(
        menu = palette.card.color(),
        control = palette.control.color(),
        inset = palette.inset.color(),
        hairline = palette.outline.color(),
        edge = ink.copy(alpha = if (isDark) 0.08f else 0.12f),
        tertiaryInk = palette.tertiaryInk.color(),
        accentText = palette.accentText.color(),
        warning = palette.warning.color(),
        primaryFill = if (palette.neutralPrimary) ink else palette.accent.color(),
        primaryInk = if (palette.neutralPrimary) palette.app.color() else palette.accentInk.color(),
        dangerInk = palette.dangerInk.color(),
        isDark = isDark,
    )
}

private val LocalSkinTokens = staticCompositionLocalOf { AppearanceSkin.DEFAULT.tokens() }

internal val skinTokens: SkinTokens
    @Composable @ReadOnlyComposable get() = LocalSkinTokens.current

/** Every slot is set: one left out would fall back to Material's own purple. */
private fun AppearanceSkin.colorScheme(): ColorScheme = colors.let { palette ->
    val app = palette.app.color()
    val ink = palette.ink.color()
    val accent = palette.accent.color()
    val accentInk = palette.accentInk.color()
    val raised = palette.raised.color()
    val card = palette.card.color()
    val control = palette.control.color()
    val success = palette.success.color()
    val error = palette.danger.color()
    val tint = if (isDark) 0.18f else 0.14f
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    base.copy(
        primary = accent, onPrimary = accentInk,
        primaryContainer = accent.copy(alpha = tint).compositeOver(app), onPrimaryContainer = ink,
        inversePrimary = accent,
        secondary = accent, onSecondary = accentInk,
        secondaryContainer = control, onSecondaryContainer = ink,
        tertiary = success, onTertiary = Color.White,
        tertiaryContainer = success.copy(alpha = tint).compositeOver(app), onTertiaryContainer = ink,
        background = app, onBackground = ink,
        surface = app, onSurface = ink,
        surfaceVariant = card, onSurfaceVariant = palette.secondaryInk.color(),
        surfaceTint = Color.Transparent,
        inverseSurface = ink, inverseOnSurface = app,
        error = error, onError = palette.dangerInk.color(),
        errorContainer = error.copy(alpha = tint).compositeOver(app), onErrorContainer = ink,
        outline = palette.outline.color(),
        outlineVariant = ink.copy(alpha = if (isDark) 0.10f else 0.14f),
        scrim = Color.Black,
        surfaceBright = raised, surfaceDim = palette.panel.color(),
        surfaceContainerLowest = palette.inset.color(),
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = raised,
        surfaceContainerHighest = control,
    )
}

@OptIn(ExperimentalTextApi::class)
private fun variableFamily(file: Int, regular: Int): FontFamily {
    fun cut(weight: FontWeight, axis: Int) =
        Font(file, weight, variationSettings = FontVariation.Settings(FontVariation.weight(axis)))
    return FontFamily(
        cut(FontWeight.Normal, regular),
        cut(FontWeight.Medium, 500),
        cut(FontWeight.SemiBold, 600),
        cut(FontWeight.Bold, 600),
    )
}

private val Geist = variableFamily(R.font.geist, regular = 415)
internal val GeistMono = variableFamily(R.font.geist_mono, regular = 415)

/**
 * Reading direction comes from the words, not from the locale's layout.
 *
 * Compose's default is [TextDirection.Unspecified], and — unlike the platform's
 * own `TextView`, whose default is `TEXT_DIRECTION_FIRST_STRONG` — it resolves
 * straight off `LocalLayoutDirection`: an RTL locale gives *every* paragraph an
 * RTL base level, English or not. On an `ar-EG` device that produced three
 * measured defects, all of them the same bidi reordering:
 *
 *  - trailing punctuation jumped to the front — *"What do you mostly want help
 *    with?"* drew as *"?What do you mostly want help with"*, because a neutral
 *    `?` at the end of an LTR run inside an RTL paragraph resolves to the
 *    paragraph level and is reordered to the paragraph's leading edge;
 *  - a counted list came out backwards — the bot's *"1 2 3 … 20"* drew as
 *    *"16 15 … 1"*, because digits are weak, the spaces between them resolve to
 *    R, and the whole sequence lays out right to left;
 *  - one-line roster previews lost their opening characters — *"error: CUA
 *    Driver is not ready…"* drew as *"ror: CUA Driver…"*, the line being aligned
 *    to the right and ellipsised at what the paragraph thought was its start.
 *
 * [TextDirection.ContentOrLtr] resolves the base level from the first strong
 * character instead: English stays LTR with its punctuation in place, Arabic a
 * user types stays RTL, and text with no strong character at all — a bare
 * number, a timestamp, a path — falls back to LTR rather than to the locale.
 * That last fallback is the one place this goes past `TextView`'s
 * `FIRST_STRONG` (which falls back to the layout direction), and it is what
 * fixes the counted list.
 *
 * It is a choice about this product, not a fact about text, and it has a price:
 * a paragraph with no strong character is anchored LTR even when an Arabic user
 * typed it — Arabic-Indic digits, an emoji-only line, bare punctuation from the
 * composer. The choice is made for what this app actually carries: counts,
 * clock times, file paths, code and command output, read left to right whoever
 * is holding the phone. If the app ever ships an RTL translation, or grows text
 * where a neutral line should follow the reader rather than the content, this
 * is the line to come back to.
 *
 * This is only about the direction glyphs are *ordered* in. Where the box sits
 * is untouched: `Row`/`Column`, `padding(start=)`, `placeRelative` and the
 * auto-mirrored icons all keep reading `LocalLayoutDirection`, so the chrome,
 * the bubble sides and the table's mirrored columns still follow the locale.
 *
 * It is set on the theme's [Typography] rather than at every call site, so it
 * reaches whatever Compose draws under this theme — the message bubbles, the
 * roster previews, the labels — by way of `LocalTextStyle` and the
 * `MaterialTheme.typography` slots, with nothing new to remember at the next
 * call site.
 *
 * Its reach ends where the theme does. Notifications are drawn by SystemUI in
 * its own window, from strings that never pass through a Compose typography, so
 * the same policy has to be carried there inside the string itself — see
 * `notifications.NotificationText`, which anchors each notification paragraph
 * that would otherwise take the shade's base direction.
 */
private fun TextStyle.readingFromContent(): TextStyle =
    copy(textDirection = TextDirection.ContentOrLtr)

private fun geist(size: Int, weight: FontWeight = FontWeight.Normal): TextStyle =
    TextStyle(
        fontFamily = Geist,
        fontSize = size.sp,
        fontWeight = weight,
        // Relative, so a call site that only sets a size keeps its proportions.
        lineHeight = (if (size >= 17) 1.3 else 1.45).em,
        letterSpacing = (if (size >= 17) -0.01 else 0.006).em,
    ).readingFromContent()

private val CompanionTypography = Typography(
    displayLarge = geist(40, FontWeight.SemiBold),
    displayMedium = geist(34, FontWeight.SemiBold),
    displaySmall = geist(30, FontWeight.SemiBold),
    headlineLarge = geist(28, FontWeight.SemiBold),
    headlineMedium = geist(26, FontWeight.SemiBold),
    headlineSmall = geist(22, FontWeight.SemiBold),
    titleLarge = geist(20, FontWeight.SemiBold),
    titleMedium = geist(17, FontWeight.SemiBold),
    titleSmall = geist(15, FontWeight.Medium),
    bodyLarge = geist(16),
    bodyMedium = geist(15),
    bodySmall = geist(13),
    labelLarge = geist(15, FontWeight.Medium),
    labelMedium = geist(13, FontWeight.Medium),
    labelSmall = geist(12, FontWeight.Medium),
)

private val CompanionShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Suppress("DEPRECATION") // Ignored from API 35, where every window draws edge to edge.
@Composable
private fun SystemBars(ground: Color, isDark: Boolean) {
    val view = LocalView.current
    val window = (LocalContext.current as? Activity)?.window
    if (window == null || view.isInEditMode) return
    SideEffect {
        window.statusBarColor = ground.toArgb()
        window.navigationBarColor = ground.toArgb()
        WindowCompat.getInsetsController(window, view).run {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
}

@Composable
fun CompanionTheme(
    skin: AppearanceSkin = AppearanceSkin.DEFAULT,
    /** Kept for existing preview and UI-test call sites during the skin migration. */
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val inForce = when (darkTheme) {
        true -> AppearanceSkin.MIDNIGHT
        false -> AppearanceSkin.LINEN
        null -> skin
    }
    val scheme = remember(inForce) { inForce.colorScheme() }
    val tokens = remember(inForce) { inForce.tokens() }
    SystemBars(ground = scheme.background, isDark = inForce.isDark)
    CompositionLocalProvider(LocalSkinTokens provides tokens) {
        MaterialTheme(
            colorScheme = scheme,
            typography = CompanionTypography,
            shapes = CompanionShapes,
            content = content,
        )
    }
}

/** SwiftUI's `Color.secondary` — the muted foreground everything quiet uses. */
val secondaryTint: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
