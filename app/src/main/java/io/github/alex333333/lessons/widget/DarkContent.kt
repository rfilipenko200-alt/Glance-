package io.github.alex333333.lessons.widget

import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.github.alex333333.lessons.MainActivity
import io.github.alex333333.lessons.R

private class Skin(
    val ink: Color,
    val grey: Color,
    val accentText: Color,
    val track: Color,
    val background: Int,
    val card: Int,
    val clockBig: Int,
    val clockSmall: Int,
    val date: Int,
)

private val Blue = Color(0xFF4F8DF7)

private val DarkSkin = Skin(
    Color(0xFFF7F8FA), Color(0xFF8D93A3), Color(0xFF7FAAF7), Color(0xFF2D2C36),
    R.drawable.dark_widget_bg, R.drawable.dark_widget_card,
    R.layout.dark_clock_big, R.layout.dark_clock_small, R.layout.dark_date,
)

private val LightSkin = Skin(
    Color(0xFF0E0D12), Color(0xFF6B7080), Color(0xFF3B6FD4), Color(0xFFE5E6EA),
    R.drawable.light_widget_bg, R.drawable.light_widget_card,
    R.layout.light_clock_big, R.layout.light_clock_small, R.layout.light_date,
)

private val LocalSkin = compositionLocalOf { DarkSkin }

@Composable
private fun Label(text: String, color: Color = LocalSkin.current.grey, size: Int = 10) = Text(
    text,
    style = TextStyle(color = ColorProvider(color), fontSize = size.sp, fontFamily = FontFamily.Monospace),
    maxLines = 1,
)

@Composable
private fun Bold(text: String, size: Int) = Text(
    text,
    style = TextStyle(color = ColorProvider(LocalSkin.current.ink), fontSize = size.sp, fontWeight = FontWeight.Bold),
    maxLines = 1,
)

@Composable
internal fun DarkContent(model: DarkModel, wide: Boolean) {
    CompositionLocalProvider(LocalSkin provides if (model.light) LightSkin else DarkSkin) {
        Root(model, wide)
    }
}

@Composable
private fun Root(model: DarkModel, wide: Boolean) {
    val modifier = GlanceModifier.fillMaxSize()
        .background(ImageProvider(LocalSkin.current.background))
        .padding(14.dp)
        .clickable(actionStartActivity<MainActivity>())
    if (wide) Wide(model, modifier) else Small(model, modifier)
}

/** A system-drawn view (clock or date) that keeps itself current without a widget redraw. */
@Composable
private fun Live(layout: Int, height: Dp) = Box(GlanceModifier.height(height)) {
    AndroidRemoteViews(RemoteViews(LocalContext.current.packageName, layout))
}

@Composable
private fun Progress(progress: Float) = LinearProgressIndicator(
    progress = progress,
    modifier = GlanceModifier.fillMaxWidth().height(5.dp),
    color = ColorProvider(Blue),
    backgroundColor = ColorProvider(LocalSkin.current.track),
)

@Composable
private fun Wide(model: DarkModel, modifier: GlanceModifier) {
    val half = (LocalSize.current.width - 40.dp) / 2
    Row(modifier) {
        Column(GlanceModifier.width(half).fillMaxHeight()) {
            Bold("Glance.", 14)
            Live(LocalSkin.current.clockBig, 60.dp)
            Label(model.status, LocalSkin.current.accentText)
            if (model.subject.isNotEmpty()) Bold(model.subject, 17)
            Spacer(GlanceModifier.defaultWeight())
            model.progress?.let {
                Progress(it)
                Spacer(GlanceModifier.height(4.dp))
            }
            if (model.footValue.isNotEmpty()) {
                Row(GlanceModifier.fillMaxWidth()) {
                    Label(model.footLabel)
                    Spacer(GlanceModifier.defaultWeight())
                    Bold(model.footValue, 13)
                }
            }
        }
        Spacer(GlanceModifier.width(12.dp))
        Column(GlanceModifier.defaultWeight().fillMaxHeight()) {
            Live(LocalSkin.current.date, 14.dp)
            Spacer(GlanceModifier.height(8.dp))
            if (model.cardTitle.isNotEmpty()) {
                Card(model, titleSize = 19)
                Spacer(GlanceModifier.defaultWeight())
                model.rows.forEach { (label, value) ->
                    Label(label, LocalSkin.current.grey, 9)
                    Label(value, LocalSkin.current.ink, 10)
                }
            }
        }
    }
}

@Composable
private fun Small(model: DarkModel, modifier: GlanceModifier) {
    val tall = LocalSize.current.height >= 270.dp
    Column(modifier) {
        Row(GlanceModifier.fillMaxWidth()) {
            Bold("Glance.", 13)
            Spacer(GlanceModifier.defaultWeight())
            Live(LocalSkin.current.date, 14.dp)
        }
        Live(LocalSkin.current.clockSmall, 52.dp)
        Label(
            if (model.subject.isEmpty()) model.status else "${model.status} · ${model.subject.uppercase()}",
            LocalSkin.current.accentText,
        )
        Spacer(GlanceModifier.defaultWeight())
        if (model.cardTitle.isNotEmpty()) Card(model, titleSize = 17)
        if (tall) {
            model.rows.forEach { (label, value) ->
                Spacer(GlanceModifier.height(10.dp))
                Row(GlanceModifier.fillMaxWidth()) {
                    Label(label)
                    Spacer(GlanceModifier.defaultWeight())
                    Label(value, LocalSkin.current.ink)
                }
            }
        }
    }
}

@Composable
private fun Card(model: DarkModel, titleSize: Int) {
    Column(
        GlanceModifier.fillMaxWidth()
            .background(ImageProvider(LocalSkin.current.card))
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Label(model.cardLabel, LocalSkin.current.grey, 8)
        Bold(model.cardTitle, titleSize)
        Label(model.cardTime, LocalSkin.current.ink, 10)
    }
}
