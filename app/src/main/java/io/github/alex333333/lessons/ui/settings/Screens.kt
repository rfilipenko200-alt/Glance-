package io.github.alex333333.lessons.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.core.Slot
import io.github.alex333333.lessons.core.slots
import io.github.alex333333.lessons.widget.darkModel
import java.time.DayOfWeek
import java.time.LocalDate

internal enum class Section(val label: String) {
    Today("СЕГОДНЯ"),
    Week("НЕДЕЛЯ"),
    Homework("ДОМАШКА"),
    Settings("НАСТРОЙКИ"),
}

/** The soft blue light in the upper left corner, as on the widgets. */
internal fun Modifier.glow(): Modifier = drawBehind {
    val center = Offset(size.width * 0.22f, size.height * 0.18f)
    val radius = size.width * 0.8f
    drawCircle(
        Brush.radialGradient(glowColors(), center, radius),
        radius,
        center,
    )
}

private fun glowColors() =
    if (Palette.light) listOf(Color(0x66B9CCF5), Color(0x00B9CCF5)) else listOf(Color(0x9922345C), Color(0x0022345C))

internal fun sans(size: TextUnit, bold: Boolean = true, color: Color = Palette.Text) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    fontSize = size,
    color = color,
)

internal fun label(size: TextUnit = 12.sp, color: Color = Palette.Secondary) =
    TextStyle(fontFamily = FontFamily.Monospace, fontSize = size, letterSpacing = 1.sp, color = color)

internal fun Modifier.card(active: Boolean = false): Modifier =
    fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(Palette.Card)
        .border(1.dp, if (active) Palette.Accent else Palette.SheetBorder, RoundedCornerShape(20.dp))

@Composable
internal fun BottomBar(selected: Section, onSelect: (Section) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Palette.Background)) {
        for (section in Section.entries) {
            val on = section == selected
            Column(
                Modifier.weight(1f).clickable { onSelect(section) }.padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(section.label, style = label(10.sp, if (on) Palette.Text else Palette.Secondary), maxLines = 1)
                Box(
                    Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (on) Palette.Accent else Color.Transparent)
                        .padding(horizontal = 18.dp)
                        .height(3.dp),
                )
            }
        }
    }
}

@Composable
internal fun TopLine(date: LocalDate) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Glance.", modifier = Modifier.weight(1f), style = sans(24.sp))
        Text(date.shortDate, style = label())
    }
}

@Composable
internal fun TodayScreen(config: Config, onSetup: () -> Unit) {
    val now = rememberNow()
    val model = darkModel(config, now)
    TopLine(now.toLocalDate())
    Text(now.toLocalTime().hhmm(), style = sans(76.sp))
    Text(model.status, style = label(13.sp, Palette.Accent))
    if (model.subject.isNotEmpty()) Text(model.subject, style = sans(32.sp))
    model.progress?.let { progress ->
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Palette.SheetBorder)) {
            Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Palette.Accent))
        }
    }
    if (model.footValue.isNotEmpty()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(model.footLabel, modifier = Modifier.weight(1f), style = label())
            Text(model.footValue, style = sans(20.sp))
        }
    }
    if (model.cardTitle.isNotEmpty()) {
        Column(Modifier.card().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(model.cardLabel, style = label(11.sp))
            Text(model.cardTitle, style = sans(28.sp))
            Text(model.cardTime, style = label(13.sp, Palette.Text))
        }
    }
    // The lessons after the one on the card.
    val time = now.toLocalTime()
    val upcoming = config.slots(now.toLocalDate()).filter { it.start.isAfter(time) }.drop(1)
    upcoming.forEach { slot ->
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
            Text("${slot.number} УРОК", style = label())
            Text(
                "${slot.subject.uppercase()} · ${slot.start.hhmm()}",
                modifier = Modifier.weight(1f).padding(start = 12.dp),
                style = label(12.sp, Palette.Text).copy(textAlign = androidx.compose.ui.text.style.TextAlign.End),
            )
        }
    }
    if (!config.hasLessons()) PillButton("НАСТРОИТЬ РАСПИСАНИЕ", onClick = onSetup)
}

@Composable
internal fun WeekScreen(config: Config) {
    val now = rememberNow()
    val today = now.toLocalDate()
    // On Sunday the coming week is more useful than the one that is over.
    val monday = if (today.dayOfWeek == DayOfWeek.SUNDAY) {
        today.plusDays(1)
    } else {
        today.minusDays((today.dayOfWeek.value - 1).toLong())
    }
    var picked by rememberSaveable { mutableIntStateOf(if (today.dayOfWeek == DayOfWeek.SUNDAY) 0 else today.dayOfWeek.value - 1) }
    val date = monday.plusDays(picked.toLong())
    TopLine(today)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(6) { index ->
            val day = monday.plusDays(index.toLong())
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (index == picked) Palette.Accent else Palette.Card)
                    .clickable { picked = index }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val ink = if (index == picked) Color.White else Palette.Text
                Text(day.dayOfWeek.shortLabel, style = label(10.sp, ink))
                Text(day.dayOfMonth.toString(), style = sans(20.sp, color = ink))
            }
        }
    }
    val slots: List<Slot> = config.slots(date)
    if (slots.isEmpty()) Text("Уроков нет", style = sans(20.sp, color = Palette.Secondary))
    val time = now.toLocalTime()
    slots.forEach { slot ->
        val active = date == today && !time.isBefore(slot.start) && time.isBefore(slot.end)
        Column(Modifier.card(active).padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(slot.subject, style = sans(21.sp))
            Text("${slot.number} УРОК · ${slot.start.hhmm()} — ${slot.end.hhmm()}", style = label())
        }
    }
}
