package io.github.alex333333.lessons.widget

import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.core.Countdown
import io.github.alex333333.lessons.core.CountdownUnit
import io.github.alex333333.lessons.core.DayOffReason
import io.github.alex333333.lessons.core.ScheduleCalculator
import io.github.alex333333.lessons.core.Slot
import io.github.alex333333.lessons.core.Upcoming
import io.github.alex333333.lessons.core.WidgetState
import io.github.alex333333.lessons.core.slots
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Everything the dark widgets show, already as text. */
internal data class DarkModel(
    val date: String,
    val status: String,
    val subject: String = "",
    val progress: Float? = null,
    val footLabel: String = "",
    val footValue: String = "",
    val cardLabel: String = "",
    val cardTitle: String = "",
    val cardTime: String = "",
    /** Label to value pairs under the card. */
    val rows: List<Pair<String, String>> = emptyList(),
    val light: Boolean = false,
)

private val months = listOf("ЯНВ", "ФЕВ", "МАР", "АПР", "МАЯ", "ИЮН", "ИЮЛ", "АВГ", "СЕН", "ОКТ", "НОЯ", "ДЕК")
private val days = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")

private fun shortDate(date: LocalDate) = "${date.dayOfMonth} ${months[date.monthValue - 1]}"

private fun hhmm(time: LocalTime) =
    "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"

private fun range(slot: Slot) = "${hhmm(slot.start)} — ${hhmm(slot.end)}"

private fun left(minutes: Int): String {
    val countdown = Countdown.of(minutes)
    return countdown.text + if (countdown.unit == CountdownUnit.Minutes) " мин" else " ч"
}

/** The break before [slot] and the lesson after it, taken from the same day. */
private fun rowsAfter(config: Config, date: LocalDate, slot: Slot): List<Pair<String, String>> {
    val after = config.slots(date).firstOrNull { !it.start.isBefore(slot.end) }
        ?: return listOf("ПОСЛЕ" to "КОНЕЦ УРОКОВ")
    return listOf(
        "ПЕРЕМЕНА" to "${hhmm(slot.end)} — ${hhmm(after.start)}",
        "${after.number} УРОК" to "${after.subject.uppercase()} · ${hhmm(after.start)}",
    )
}

private fun DarkModel.withCard(config: Config, upcoming: Upcoming?, label: String): DarkModel {
    upcoming ?: return this
    return copy(
        cardLabel = label,
        cardTitle = upcoming.slot.subject,
        cardTime = range(upcoming.slot),
        rows = rowsAfter(config, upcoming.date, upcoming.slot),
    )
}

internal fun darkModel(config: Config, now: LocalDateTime): DarkModel =
    content(config, now).copy(light = config.light)

private fun content(config: Config, now: LocalDateTime): DarkModel {
    val today = now.toLocalDate()
    val date = "${days[today.dayOfWeek.value - 1]}, ${shortDate(today)}"
    return when (val state = ScheduleCalculator.stateAt(config, now)) {
        WidgetState.NotConfigured -> DarkModel(date, "НЕТ РАСПИСАНИЯ", subject = "Нажми, чтобы добавить")

        is WidgetState.Lesson -> DarkModel(
            date = date,
            status = "СЕЙЧАС",
            subject = state.current.subject,
            progress = state.progress,
            footLabel = "ДО ЗВОНКА",
            footValue = left(state.minutesLeft),
        ).withCard(
            config,
            state.next,
            if (state.next?.daysAhead == 0) "СЛЕДУЮЩИЙ УРОК" else "СЛЕДУЮЩИЙ ДЕНЬ",
        )

        is WidgetState.Break -> DarkModel(
            date = date,
            status = "ПЕРЕМЕНА",
            footLabel = "ДО УРОКА",
            footValue = left(state.minutesUntil),
        ).withCard(config, Upcoming(state.next, today, 0), "СЛЕДУЮЩИЙ УРОК")

        is WidgetState.BeforeSchool -> DarkModel(
            date = date,
            status = "ДО НАЧАЛА",
            footLabel = "ДО УРОКА",
            footValue = left(state.minutesUntil),
        ).withCard(config, Upcoming(state.next, today, 0), "ПЕРВЫЙ УРОК")

        is WidgetState.DayOff -> DarkModel(
            date = date,
            status = when (state.reason) {
                DayOffReason.Cancelled -> "УРОКИ ОТМЕНЕНЫ"
                DayOffReason.Finished -> "НА СЕГОДНЯ ВСЁ"
                DayOffReason.NoLessons -> "ВЫХОДНОЙ"
            },
        ).withCard(
            config,
            state.next,
            if (state.next.daysAhead == 1) "ЗАВТРА" else "${days[state.next.day.value - 1]}, ${shortDate(state.next.date)}",
        )

        is WidgetState.Holidays -> DarkModel(
            date = date,
            status = "КАНИКУЛЫ",
            footLabel = "ДО УЧЁБЫ",
            footValue = "${state.daysLeft} дн.",
        ).withCard(config, state.next, "ПЕРВЫЙ УРОК")
    }
}
