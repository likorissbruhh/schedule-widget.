package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences(ScheduleWidget.PREFS, Context.MODE_PRIVATE)

        fun setClass(cls: String) {
            prefs.edit().putString(ScheduleWidget.KEY_CLASS, cls).apply()
            refreshWidgets()
        }

        findViewById<Button>(R.id.btn8a).setOnClickListener { setClass("8а") }
        findViewById<Button>(R.id.btn8b).setOnClickListener { setClass("8б") }
        findViewById<Button>(R.id.btn9a).setOnClickListener { setClass("9а") }
        findViewById<Button>(R.id.btn11a).setOnClickListener { setClass("11а") }
    }

    private fun refreshWidgets() {
        val awm = AppWidgetManager.getInstance(this)
        val ids = awm.getAppWidgetIds(ComponentName(this, ScheduleWidget::class.java))
        ids.forEach { ScheduleWidget.updateWidget(this, awm, it) }
    }
}
