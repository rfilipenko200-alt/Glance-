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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import io.github.alex333333.lessons.core.Config
import io.github.alex333333.lessons.core.slots
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

private data class Task(val id: Long, val subject: String, val text: String, val due: LocalDate?, val done: Boolean)

/** Homework lives apart from the schedule, so editing one can't damage the other. */
private fun load(json: String?): List<Task> = runCatching {
    val array = JSONArray(json ?: "[]")
    List(array.length()) { index ->
        val item = array.getJSONObject(index)
        Task(
            id = item.getLong("id"),
            subject = item.getString("subject"),
            text = item.getString("text"),
            due = item.optString("due").takeIf { it.isNotEmpty() }?.let(LocalDate::parse),
            done = item.getBoolean("done"),
        )
    }
}.getOrDefault(emptyList())

private fun save(tasks: List<Task>): String = JSONArray().apply {
    tasks.forEach {
        put(
            JSONObject()
                .put("id", it.id)
                .put("subject", it.subject)
                .put("text", it.text)
                .put("due", it.due?.toString() ?: "")
                .put("done", it.done),
        )
    }
}.toString()

/** The next day after today that has a lesson of [subject]. */
private fun nextLesson(config: Config, subject: String): LocalDate? {
    val today = LocalDate.now()
    return (1L..60L).map { today.plusDays(it) }
        .firstOrNull { date -> config.slots(date).any { it.subject == subject } }
}

@Composable
internal fun HomeworkScreen(config: Config) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("homework", 0) }
    var tasks by remember { mutableStateOf(load(prefs.getString("tasks", null))) }
    var adding by remember { mutableStateOf(false) }
    fun change(updated: List<Task>) {
        tasks = updated
        prefs.edit().putString("tasks", save(updated)).apply()
    }

    TopLine(LocalDate.now())
    val open = tasks.count { !it.done }
    Text(
        if (open == 0) "Всё сделано" else "$open ${plural(open, "задание", "задания", "заданий")}",
        style = sans(32.sp),
    )
    tasks.sortedWith(compareBy<Task> { it.done }.thenBy { it.due ?: LocalDate.MAX }).forEach { task ->
        Row(
            Modifier.card().clickable { change(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }) }
                .padding(start = 18.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val due = task.due?.let { " · к ${it.dayMonth}" } ?: ""
                Text(task.subject.uppercase() + if (task.done) " · СДЕЛАНО" else due, style = label(11.sp))
                Text(
                    task.text,
                    style = sans(19.sp, color = if (task.done) Palette.Secondary else Palette.Text)
                        .copy(textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None),
                )
            }
            DeleteButton("Удалить задание") { change(tasks.filter { it.id != task.id }) }
        }
    }
    PillButton("+ ДОБАВИТЬ ЗАДАНИЕ", onClick = { adding = true })

    if (adding) {
        val subjects = remember(config) { config.week.flatten().map { it.trim() }.filter { it.isNotEmpty() }.distinct() }
        var subject by remember { mutableStateOf(subjects.firstOrNull().orEmpty()) }
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adding = false },
            containerColor = Palette.Card,
            title = { Text("Новое задание", style = sans(20.sp)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (subjects.isEmpty()) {
                        OutlinedTextField(subject, { subject = it }, label = { Text("Предмет") }, singleLine = true)
                    } else {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            subjects.forEach { name ->
                                Text(
                                    name,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (name == subject) Palette.Accent else Palette.Background)
                                        .clickable { subject = name }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    style = sans(14.sp, color = if (name == subject) Color.White else Palette.Text),
                                )
                            }
                        }
                    }
                    OutlinedTextField(text, { text = it }, label = { Text("Что задали") })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = subject.isNotBlank() && text.isNotBlank(),
                    onClick = {
                        val name = subject.trim()
                        change(tasks + Task(System.currentTimeMillis(), name, text.trim(), nextLesson(config, name), false))
                        adding = false
                    },
                ) { Text("Добавить") }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text("Отмена") } },
        )
    }
}
