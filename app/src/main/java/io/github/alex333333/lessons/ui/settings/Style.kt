package io.github.alex333333.lessons.ui.settings

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Montserrat (OFL), one variable file; [weight] is baked into the typeface. */
internal fun montserrat(context: android.content.Context, weight: Int): Typeface =
    Typeface.Builder(context.assets, "fonts/Montserrat.ttf")
        .setFontVariationSettings("'wght' $weight")
        .setWeight(weight)
        .build() ?: Typeface.DEFAULT_BOLD

@Composable
private fun family(weight: Int): FontFamily {
    val context = LocalContext.current
    return remember(context, weight) { FontFamily(montserrat(context, weight)) }
}

/** Wide, heavy headlines. */
@Composable
internal fun heading(size: TextUnit, color: Color = Palette.Text) = TextStyle(
    fontFamily = family(900),
    fontSize = size,
    lineHeight = size * 1.2f,
    color = color,
    fontSynthesis = FontSynthesis.None,
)

@Composable
internal fun body(size: TextUnit, color: Color = Palette.Text, strong: Boolean = false) = TextStyle(
    fontFamily = family(if (strong) 700 else 500),
    fontSize = size,
    color = color,
    fontSynthesis = FontSynthesis.None,
)

/** A rounded group of rows. */
@Composable
internal fun Sheet(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Palette.Card),
        content = content,
    )
}

@Composable
internal fun RowDivider(start: Int = 62) {
    HorizontalDivider(Modifier.padding(start = start.dp, end = 16.dp), thickness = 1.dp, color = Palette.Divider)
}

/** The one loud button of a screen. */
@Composable
internal fun SolidButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.Text)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = body(16.sp, Palette.Background, strong = true))
    }
}
