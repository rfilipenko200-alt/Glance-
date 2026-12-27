package io.github.alex333333.lessons.ui.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.widget.DarkSmallReceiver
import io.github.alex333333.lessons.widget.DarkWideReceiver
import io.github.alex333333.lessons.widget.LessonWidgetReceiver
import java.time.LocalDate

internal val SettingsTab.title: String
    get() = when (this) {
        SettingsTab.Bells -> "Звонки"
        SettingsTab.Week -> "Предметы по дням"
        SettingsTab.Changes -> "Замены и каникулы"
        SettingsTab.Look -> "Тема и шрифт"
    }

@Composable
private fun Entry(title: String, onClick: () -> Unit) {
    Row(
        Modifier.clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, modifier = Modifier.weight(1f), style = body(17.sp, strong = true))
        ChevronIcon(forward = true, color = Palette.Secondary)
    }
}

/** The list of settings pages under a summary of the timetable. */
@Composable
internal fun SettingsHome(config: Config, onOpen: (SettingsTab) -> Unit, onWidgets: () -> Unit) {
    TopLine("Настройки", LocalDate.now())
    Sheet {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Моё расписание", style = heading(22.sp))
            val summary = config.bells.firstOrNull()
                ?.let { "${lessonsLabel(config.bells.size)} в день · с ${it.start.hhmm()}" }
                ?: "Звонки ещё не заданы"
            Text(summary, style = body(14.sp, Palette.Secondary))
            SolidButton("Изменить расписание") { onOpen(SettingsTab.Bells) }
        }
    }
    Sheet {
        SettingsTab.entries.forEach { tab ->
            Entry(tab.title) { onOpen(tab) }
            RowDivider(18)
        }
        Entry("Виджеты", onWidgets)
    }
}

/** Asks the launcher to put a widget on the home screen. */
@Composable
internal fun WidgetsPage() {
    val context = LocalContext.current
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) {
        Text("Добавьте виджет через долгое нажатие на рабочем столе.", style = body(15.sp, Palette.Secondary))
        return
    }
    fun pin(receiver: Class<*>) {
        manager.requestPinAppWidget(ComponentName(context, receiver), null, null)
    }
    SolidButton("Добавить 4×2") { pin(DarkWideReceiver::class.java) }
    SolidButton("Добавить 2×2") { pin(DarkSmallReceiver::class.java) }
    SolidButton("Добавить точечный") { pin(LessonWidgetReceiver::class.java) }
}
