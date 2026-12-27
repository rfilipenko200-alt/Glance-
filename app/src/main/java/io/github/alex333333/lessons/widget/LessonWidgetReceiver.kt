package io.github.alex333333.lessons.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class LessonWidgetReceiver : GlanceAppWidgetReceiver() {

    // Placing or updating a widget runs provideGlance, which schedules the next redraw.
    override val glanceAppWidget: GlanceAppWidget = LessonWidget()
}
