package io.github.alex333333.lessons.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal enum class Section(val label: String) {
    Today("Сегодня"),
    Week("Неделя"),
    Homework("Домашка"),
    Settings("Настройки"),
}

/** Own icons, about the school day: a lesson timer, a week of bars, a tick, three sliders. */
@Composable
private fun NavIcon(section: Section, selected: Boolean) {
    val color = if (selected) Palette.Text else Palette.Muted
    Canvas(Modifier.size(28.dp)) {
        val u = size.width / 28
        val line = 2.4f * u
        fun stroke(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), line, StrokeCap.Round)
        when (section) {
            Section.Today -> {
                drawCircle(color, 11f * u, style = Stroke(line))
                drawArc(color, -90f, 250f, true, Offset(7f * u, 7f * u), Size(14f * u, 14f * u))
            }
            Section.Week -> listOf(13f, 6f, 10f, 4f, 16f).forEachIndexed { index, top ->
                val x = 4f + index * 5f
                stroke(x, top, x, 24f)
            }
            Section.Homework -> {
                stroke(17f, 4f, 5f, 4f)
                stroke(5f, 4f, 5f, 24f)
                stroke(5f, 24f, 23f, 24f)
                stroke(23f, 24f, 23f, 15f)
                stroke(10f, 13f, 14f, 17f)
                stroke(14f, 17f, 24f, 5f)
            }
            Section.Settings -> listOf(6f to 18f, 14f to 9f, 22f to 15f).forEach { (y, knob) ->
                stroke(3f, y, 25f, y)
                drawCircle(color, 3.6f * u, Offset(knob * u, y * u))
            }
        }
    }
}

@Composable
internal fun BottomBar(selected: Section, onSelect: (Section) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Palette.Background)) {
        HorizontalDivider(thickness = 1.dp, color = Palette.Divider)
        Row(Modifier.fillMaxWidth()) {
            for (section in Section.entries) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable(role = Role.Tab) { onSelect(section) }
                        .semantics { contentDescription = section.label },
                    contentAlignment = Alignment.Center,
                ) {
                    NavIcon(section, section == selected)
                }
            }
        }
    }
}
