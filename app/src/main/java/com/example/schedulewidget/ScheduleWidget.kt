package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.util.*

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onEnabled(context: Context) { ScheduleUpdater.start(context) }
    override fun onDisabled(context: Context) { ScheduleUpdater.stop(context) }

    companion object {
        const val PREFS = "schedule_prefs"
        const val KEY_CLASS = "class_name"

        val bellTimes = listOf(
            "08:00" to "08:40",
            "09:00" to "09:40",
            "10:00" to "10:40",
            "11:00" to "11:40",
            "12:00" to "12:40",
            "13:00" to "13:40",
            "13:50" to "14:30",
            "14:40" to "15:20",
            "15:30" to "16:10"
        )

        val schedule8a = listOf(
            "—",
            "—",
            "Алгебра 38А",
            "География 7В",
            "Ин.язык 32Б",
            "Физ-ра",
            "Лит-ра 6А",
            "Биология 1Г"
        )

        val schedule8b = listOf(
            "—",
            "ОБЖ 27Б",
            "Ин.язык 32Б",
            "Рус.язык 6А",
            "Алгебра 38А",
            "Лит-ра 6А",
            "Биология 1Г",
            "География 7В"
        )

        val schedule9a = listOf(
            "Рус.язык 27А",
            "Химия 7В",
            "Вероятность 33",
            "Алгебра 33",
            "Биология 7В",
            "—",
            "Физика 21А"
        )

        val schedule11a = listOf(
            "физика (пр)",
            "физика (пр)",
            "—",
            "Геометрия 38А",
            "Ин.язык 6А",
            "Лит-ра 27А",
            "Информатика (база)",
            "Физика (база)",
            "Физика (база)"
        )

        fun getSchedule(context: Context): List<String> {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return when (prefs.getString(KEY_CLASS, "8б")) {
                "8а" -> schedule8a
                "9а" -> schedule9a
                "11а" -> schedule11a
                else -> schedule8b
            }
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            val now = Calendar.getInstance()
            val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val schedule = getSchedule(context)

            var statusText = ""
            var nextLessonText = ""

            var currentIdx = -1
            for (i in bellTimes.indices) {
                val start = toMinutes(bellTimes[i].first)
                val end = toMinutes(bellTimes[i].second)
                if (nowMinutes in start until end) {
                    currentIdx = i
                    val left = end - nowMinutes
                    statusText = "Сейчас: ${schedule.getOrElse(i) { "—" }}\nДо звонка: $left мин"
                    break
                }
            }

            if (currentIdx == -1) {
                for (i in bellTimes.indices) {
                    val start = toMinutes(bellTimes[i].first)
                    if (nowMinutes < start) {
                        val left = start - nowMinutes
                        statusText = "Перемена\nДо урока $left мин"
                        nextLessonText = "Далее: ${schedule.getOrElse(i) { "—" }}"
                        break
                    }
                }
                if (statusText.isEmpty()) statusText = "Уроки закончились"
            } else {
                val nextIdx = currentIdx + 1
                if (nextIdx < schedule.size) nextLessonText = "Далее: ${schedule[nextIdx]}"
            }

            val sb = StringBuilder()
            for (i in schedule.indices) {
                if (i < bellTimes.size) {
                    val start = bellTimes[i].first
                    sb.append("$start  ${schedule[i]}\n")
                }
            }

            views.setTextViewText(R.id.tvStatus, statusText)
            views.setTextViewText(R.id.tvNext, nextLessonText)
            views.setTextViewText(R.id.tvSchedule, sb.toString().trim())

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun toMinutes(time: String): Int {
            val p = time.split(":")
            return p[0].toInt() * 60 + p[1].toInt()
        }
    }
}
