package io.github.alex333333.lessons.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alex333333.lessons.core.Bell
import io.github.alex333333.lessons.core.Config
import java.time.LocalTime

/** All bells at once; lessons that would run past midnight are left out. */
private fun makeBells(first: Int, count: Int, length: Int, rest: Int, bigAfter: Int, big: Int): List<Bell> {
    val bells = mutableListOf<Bell>()
    var start = first
    for (number in 1..count) {
        val end = start + length
        if (end >= 24 * 60) break
        bells += Bell(timeOf(start), timeOf(end))
        start = end + if (number == bigAfter) big else rest
    }
    return bells
}

private fun timeOf(minutes: Int): LocalTime = LocalTime.of(minutes / 60, minutes % 60)

@Composable
internal fun BulkBells(config: Config, onUpdate: ConfigUpdate) {
    var first by rememberSaveable { mutableIntStateOf(8 * 60 + 30) }
    var count by rememberSaveable { mutableIntStateOf(6) }
    var length by rememberSaveable { mutableIntStateOf(45) }
    var rest by rememberSaveable { mutableIntStateOf(10) }
    var bigAfter by rememberSaveable { mutableIntStateOf(0) }
    var big by rememberSaveable { mutableIntStateOf(20) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val bells = makeBells(first, count, length, rest, bigAfter, big)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Palette.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("ВСЕ ЗВОНКИ СРАЗУ", style = monoStyle(11.sp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Первый урок в", modifier = Modifier.weight(1f), style = bodyStyle(16.sp))
            TimeButton(timeOf(first), bodyStyle(22.sp, medium = true), "Изменить начало первого урока") { picking = true }
        }
        Stepper("Уроков", count.toString(), { count = (count - 1).coerceAtLeast(1) }, { count = (count + 1).coerceAtMost(12) })
        Stepper("Урок, мин", length.toString(), { length = (length - 5).coerceAtLeast(20) }, { length = (length + 5).coerceAtMost(120) })
        Stepper("Перемена, мин", rest.toString(), { rest = (rest - 5).coerceAtLeast(0) }, { rest = (rest + 5).coerceAtMost(60) })
        Stepper(
            "Большая после урока",
            if (bigAfter == 0) "нет" else bigAfter.toString(),
            { bigAfter = (bigAfter - 1).coerceAtLeast(0) },
            { bigAfter = (bigAfter + 1).coerceAtMost(11) },
        )
        if (bigAfter > 0) {
            Stepper("Большая, мин", big.toString(), { big = (big - 5).coerceAtLeast(5) }, { big = (big + 5).coerceAtMost(90) })
        }
        Text(
            bells.joinToString("\n") { "${it.start.hhmm()} — ${it.end.hhmm()}" },
            style = monoStyle(12.sp, color = Palette.Soft),
        )
        PillButton(
            text = if (config.bells.isEmpty()) "ПОСТАВИТЬ" else "ЗАМЕНИТЬ ЗВОНКИ",
            onClick = { onUpdate { it.copy(bells = bells) } },
        )
    }

    if (picking) {
        TimeDialog(
            title = "Начало первого урока",
            initial = timeOf(first),
            onDismiss = { picking = false },
            onConfirm = {
                first = it.hour * 60 + it.minute
                picking = false
            },
        )
    }
}

@Composable
private fun Stepper(label: String, value: String, onLess: () -> Unit, onMore: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), style = bodyStyle(15.sp))
        Round("−", "$label: меньше", onLess)
        Text(value, modifier = Modifier.width(48.dp), style = bodyStyle(17.sp, medium = true).copy(textAlign = TextAlign.Center))
        Round("+", "$label: больше", onMore)
    }
}

@Composable
private fun Round(sign: String, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(1.dp, Palette.Border, CircleShape)
            .clickable(onClickLabel = description, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(sign, style = bodyStyle(20.sp))
    }
}
