package io.github.alex333333.lessons.ui.settings

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import io.github.alex333333.lessons.core.FontChoice
import io.github.alex333333.lessons.core.FontWeightChoice
import io.github.alex333333.lessons.ui.AppFonts

/** Graphite or white, with a blue accent. Reading a colour recomposes when the theme flips. */
internal object Palette {
    var light by mutableStateOf(false)

    val Background: Color get() = if (light) Color(0xFFF2F2F2) else Color(0xFF0B0B0B)
    val Card: Color get() = if (light) Color(0xFFFFFFFF) else Color(0xFF1C1C1C)
    val WidgetCard: Color get() = if (light) Color(0xFFFFFFFF) else Color(0xFF1C1C1C)
    val WidgetDotOff: Color get() = if (light) Color(0xFFE4E4E8) else Color(0xFF2E2E30)
    val Band: Color get() = if (light) Color(0xFFE3E9FA) else Color(0xFF2A2A2D)
    val SheetBorder: Color get() = if (light) Color(0xFFE4E5E9) else Color(0xFF2E2E30)
    val Border: Color get() = if (light) Color(0xFFC9CAD0) else Color(0xFF3A3A3E)
    val Divider: Color get() = if (light) Color(0xFFE9EAEE) else Color(0xFF262629)
    val Muted: Color get() = if (light) Color(0xFFA4A7B0) else Color(0xFF5C5C60)
    val Placeholder: Color get() = if (light) Color(0xFF8A8D96) else Color(0xFF727276)
    val DotOff: Color get() = if (light) Color(0xFFE9E9ED) else Color(0xFF1F1F21)
    val Text: Color get() = if (light) Color(0xFF0E0D12) else Color(0xFFFFFFFF)
    val Secondary: Color get() = if (light) Color(0xFF6B7080) else Color(0xFF9A9A9E)
    val Soft: Color get() = if (light) Color(0xFF3C3F4A) else Color(0xFFC4C4C8)
    val Accent: Color get() = if (light) Color(0xFF0B0B0B) else Color(0xFFFFFFFF)
    val Error: Color get() = if (light) Color(0xFFD93636) else Color(0xFFFF5A5A)
    val ActiveHint: Color get() = if (light) Color(0xFFC4C4C8) else Color(0xFF4A4A4E)
}

/** Bundled fonts wrapped for Compose. Weights are baked into each typeface (variable fonts). */
@Immutable
internal class SettingsFonts(
    val mono: FontFamily,
    val monoBold: FontFamily,
    val body: FontFamily,
    val bodyMedium: FontFamily,
)

internal val LocalSettingsFonts = staticCompositionLocalOf<SettingsFonts> { error("SettingsTheme is missing") }

@Composable
internal fun SettingsTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val fonts = remember(context) {
        SettingsFonts(
            mono = FontFamily(AppFonts.mono(context, 400)),
            monoBold = FontFamily(AppFonts.mono(context, 700)),
            body = FontFamily(AppFonts.subject(context, FontChoice.RobotoSerif, 400)),
            bodyMedium = FontFamily(AppFonts.subject(context, FontChoice.RobotoSerif, 500)),
        )
    }
    // Only the time picker dialog and text selection read the Material scheme.
    val base = if (Palette.light) lightColorScheme() else darkColorScheme()
    val colors = base.copy(
        primary = Palette.Accent,
        onPrimary = Palette.Background,
        primaryContainer = Palette.Text,
        onPrimaryContainer = Palette.Background,
        background = Palette.Background,
        onBackground = Palette.Text,
        surface = Palette.Card,
        onSurface = Palette.Text,
        surfaceVariant = Palette.Divider,
        onSurfaceVariant = Palette.Secondary,
        surfaceTint = Color.Transparent,
        surfaceContainerHigh = Palette.Card,
        surfaceContainerHighest = Palette.Divider,
        outline = Palette.Border,
        outlineVariant = Palette.Divider,
        error = Palette.Error,
    )
    MaterialTheme(colorScheme = colors) {
        CompositionLocalProvider(
            LocalSettingsFonts provides fonts,
            LocalContentColor provides Palette.Text,
            content = content,
        )
    }
}

/** Typeface for subject names in the user's chosen font and weight. */
@Composable
internal fun rememberSubjectFont(font: FontChoice, weight: FontWeightChoice): FontFamily {
    val context = LocalContext.current
    return remember(context, font, weight) { FontFamily(AppFonts.subject(context, font, weight.weight)) }
}

/** Small caps labels in Martian Mono. */
@Composable
@ReadOnlyComposable
internal fun monoStyle(
    size: TextUnit,
    bold: Boolean = false,
    color: Color = Palette.Secondary,
    spacing: Float = 0.08f,
): TextStyle {
    val fonts = LocalSettingsFonts.current
    return TextStyle(
        fontFamily = if (bold) fonts.monoBold else fonts.mono,
        fontSize = size,
        letterSpacing = spacing.em,
        color = color,
        fontSynthesis = FontSynthesis.None,
    )
}

/** Body copy in Roboto Serif. */
@Composable
@ReadOnlyComposable
internal fun bodyStyle(size: TextUnit, medium: Boolean = false, color: Color = Palette.Text): TextStyle {
    val fonts = LocalSettingsFonts.current
    return TextStyle(
        fontFamily = if (medium) fonts.bodyMedium else fonts.body,
        fontSize = size,
        color = color,
        fontSynthesis = FontSynthesis.None,
    )
}

/** Subject names in a typeface from [rememberSubjectFont]. */
internal fun subjectStyle(family: FontFamily, size: TextUnit, color: Color = Palette.Text): TextStyle =
    TextStyle(fontFamily = family, fontSize = size, color = color, fontSynthesis = FontSynthesis.None)
