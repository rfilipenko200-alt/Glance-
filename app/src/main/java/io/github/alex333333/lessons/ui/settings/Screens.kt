package io.github.alex333333.lessons.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.core.ScheduleCalculator
import io.github.alex333333.lessons.core.Slot
import io.github.alex333333.lessons.core.WidgetState
import io.github.alex333333.lessons.core.slots
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
internal fun TopLine(title: String, date: LocalDate) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), style = heading(28.sp))
        Text("${date.dayOfWeek.shortLabel.lowercase()}, ${date.spoken}", style = body(13.sp, Palette.Secondary))
    }
}

private fun duration(minutes: Int): String =
    if (minutes < 60) {
        "$minutes ${plural(minutes, "минута", "минуты", "минут")}"
    } else {
        "${minutes / 60} ч ${minutes % 60} мин"
    }

/** The picture, the headline and the small line under it. */
private class Hero(val picture: String, val title: String, val line: String)

private fun hero(state: WidgetState): Hero = when (state) {
    WidgetState.NotConfigured -> Hero("?", "Пока пусто", "Добавьте звонки и предметы")
    is WidgetState.Lesson -> Hero(
        short(state.minutesLeft),
        "${state.current.subject},\nещё ${duration(state.minutesLeft)}",
        "${state.current.number} урок · до ${state.current.end.hhmm()}",
    )
    is WidgetState.Break -> Hero(
        short(state.minutesUntil),
        "Перемена,\nещё ${duration(state.minutesUntil)}",
        "Потом ${state.next.subject} в ${state.next.start.hhmm()}",
    )
    is WidgetState.BeforeSchool -> Hero(
        short(state.minutesUntil),
        "До начала\n${duration(state.minutesUntil)}",
        "Первый урок в ${state.next.start.hhmm()}",
    )
    is WidgetState.DayOff -> Hero(
        state.next.slot.start.hhmm(),
        "Сегодня\nсвободно",
        "Дальше ${if (state.next.daysAhead == 1) "завтра" else state.next.date.spoken} в ${state.next.slot.start.hhmm()}",
    )
    is WidgetState.Holidays -> Hero(
        state.daysLeft.toString(),
        "Каникулы,\nещё ${state.daysLeft} ${plural(state.daysLeft, "день", "дня", "дней")}",
        "До ${state.holiday.last.spoken}",
    )
}

private fun short(minutes: Int) =
    if (minutes < 60) minutes.toString() else "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"

@Composable
internal fun TodayScreen(config: Config, onSetup: () -> Unit) {
    val now = rememberNow()
    val state = ScheduleCalculator.stateAt(config, now)
    val view = hero(state)
    TopLine("Glance", now.toLocalDate())
    Halftone(view.picture, Modifier.fillMaxWidth().height(260.dp))
    Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(view.title, style = heading(30.sp))
        Text(view.line, style = body(16.sp, Palette.Secondary))
    }

    val date = if (state is WidgetState.DayOff) state.next.date else now.toLocalDate()
    val lessons = config.slots(date).filter { date != now.toLocalDate() || it.start.isAfter(now.toLocalTime()) }
    if (lessons.isNotEmpty()) {
        Text("Дальше", modifier = Modifier.padding(start = 4.dp, top = 8.dp), style = heading(18.sp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            lessons.forEach { slot ->
                Column(
                    Modifier
                        .width(150.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Palette.Card)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(slot.subject, style = body(15.sp, strong = true), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(slot.start.hhmm(), style = body(13.sp, Palette.Secondary))
                }
            }
        }
    }
    if (!config.hasLessons()) SolidButton("Настроить расписание", onClick = onSetup)
}

/** The floating plate with the lesson that comes next; nothing when there is none. */
@Composable
internal fun NextBar(config: Config) {
    val now: LocalDateTime = rememberNow()
    val state = ScheduleCalculator.stateAt(config, now)
    val slot: Slot
    val caption: String
    when (state) {
        is WidgetState.Lesson -> {
            val next = state.next ?: return
            slot = next.slot
            caption = if (next.daysAhead == 0) "следующий урок" else next.date.spoken
        }
        is WidgetState.Break -> {
            slot = state.next
            caption = "после перемены"
        }
        is WidgetState.BeforeSchool -> {
            slot = state.next
            caption = "первый урок"
        }
        is WidgetState.DayOff -> {
            slot = state.next.slot
            caption = if (state.next.daysAhead == 1) "завтра" else state.next.date.spoken
        }
        else -> return
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Palette.SheetBorder),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Palette.Text), contentAlignment = Alignment.Center) {
                Text(slot.number.toString(), style = body(17.sp, Palette.Background, strong = true))
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(slot.subject, style = body(16.sp, strong = true), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(caption, style = body(13.sp, Palette.Secondary), maxLines = 1)
            }
            Text(slot.start.hhmm(), style = heading(17.sp))
        }
        // How much of the running lesson is behind.
        if (state is WidgetState.Lesson) {
            Box(Modifier.fillMaxWidth(state.progress).height(3.dp).background(Palette.Text))
        }
    }
}

private val dayNames = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота")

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
    TopLine("Неделя", today)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(6) { index ->
            val day = monday.plusDays(index.toLong())
            val count = config.slots(day).size
            Column(Modifier.width(132.dp).clickable { picked = index }) {
                Box(
                    Modifier
                        .size(132.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (index == picked) Palette.Band else Palette.Card),
                ) {
                    Halftone(
                        day.dayOfWeek.shortLabel,
                        Modifier.fillMaxWidth().fillMaxHeight().padding(8.dp),
                        pitch = 5.dp,
                        ghost = true,
                    )
                }
                Text(
                    dayNames[index],
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                    style = body(14.sp, if (index == picked) Palette.Text else Palette.Secondary, strong = true),
                    maxLines = 1,
                )
                Text(lessonsLabel(count), modifier = Modifier.padding(start = 4.dp), style = body(12.sp, Palette.Secondary))
            }
        }
    }
    val slots = config.slots(date)
    val time = now.toLocalTime()
    if (slots.isEmpty()) {
        Text("Уроков нет", modifier = Modifier.padding(4.dp), style = heading(20.sp, Palette.Secondary))
    } else {
        Sheet {
            slots.forEachIndexed { index, slot ->
                val active = date == today && !time.isBefore(slot.start) && time.isBefore(slot.end)
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(if (active) Palette.Text else Palette.Card),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            slot.number.toString(),
                            style = body(14.sp, if (active) Palette.Background else Palette.Secondary, strong = true),
                        )
                    }
                    Text(
                        slot.subject,
                        modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                        style = body(17.sp, strong = true),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(slot.start.hhmm(), style = body(14.sp, Palette.Secondary))
                }
                if (index < slots.lastIndex) RowDivider()
            }
        }
    }
}
