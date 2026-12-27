package io.github.alex333333.lessons.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import io.github.alex333333.lessons.data.ConfigRepository
import kotlinx.coroutines.flow.first

/** The dark "Glance." widgets: 4×2 and 2×2 share the data and differ in layout. */
abstract class DarkWidget(private val wide: Boolean) : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = ConfigRepository.get(context)
        val initial = repository.config.first()
        WidgetUpdateScheduler.schedule(context, initial)

        provideContent {
            val config by repository.config.collectAsState(initial)
            val now by currentMinute()
            DarkContent(darkModel(config, now), wide)
        }
    }
}

class DarkWideWidget : DarkWidget(wide = true)

class DarkSmallWidget : DarkWidget(wide = false)

class DarkWideReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DarkWideWidget()
}

class DarkSmallReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DarkSmallWidget()
}
