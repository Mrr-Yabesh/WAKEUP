package com.wakeup.alarm

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(10, 10, 12)
        window.navigationBarColor = android.graphics.Color.rgb(10, 10, 12)
        requestNotificationPermission()
        requestExactAlarmAccessIfNeeded()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(android.graphics.Color.rgb(10, 10, 12))
        }
        val title = TextView(this).apply {
            text = "WAKEUP"
            textSize = 27f
            letterSpacing = .16f
            setTextColor(android.graphics.Color.WHITE)
        }
        val subtitle = TextView(this).apply {
            text = "Make every morning count."
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(160, 160, 170))
            setPadding(0, 6, 0, 24)
        }
        val add = Button(this).apply {
            text = "+  Add alarm"
            isAllCaps = false
            setOnClickListener { chooseTime() }
        }
        val section = TextView(this).apply {
            text = "YOUR ALARMS"
            textSize = 12f
            letterSpacing = .12f
            setTextColor(android.graphics.Color.rgb(150, 150, 160))
            setPadding(0, 28, 0, 12)
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(title); root.addView(subtitle); root.addView(add); root.addView(section); root.addView(list)
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        renderAlarms()
    }

    override fun onResume() {
        super.onResume()
        if (::list.isInitialized) renderAlarms()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 20)
        }
    }

    private fun requestExactAlarmAccessIfNeeded() {
        if (Build.VERSION.SDK_INT >= 31) {
            val am = getSystemService(ALARM_SERVICE) as android.app.AlarmManager
            if (!am.canScheduleExactAlarms()) {
                try { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))) } catch (_: Exception) {}
            }
        }
    }

    private fun chooseTime() {
        val now = Calendar.getInstance()
        TimePickerDialog(this, { _, hour, minute ->
            val id = AlarmStore.nextId(this)
            val item = AlarmItem(id, hour, minute, true, "Alarm")
            val alarms = AlarmStore.all(this).apply { add(item) }
            AlarmStore.save(this, alarms)
            AlarmScheduler.schedule(this, item)
            renderAlarms()
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show()
    }

    private fun renderAlarms() {
        list.removeAllViews()
        val alarms = AlarmStore.all(this)
        if (alarms.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No alarms yet. Tap Add alarm to create your first one."
                textSize = 15f
                setTextColor(android.graphics.Color.rgb(180, 180, 190))
                setPadding(0, 18, 0, 18)
            }
            list.addView(empty)
        }
        alarms.forEach { alarm ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(16, 14, 12, 14)
                setBackgroundColor(android.graphics.Color.rgb(27, 27, 32))
            }
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val time = TextView(this).apply {
                text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute)
                textSize = 30f
                setTextColor(if (alarm.enabled) android.graphics.Color.WHITE else android.graphics.Color.GRAY)
            }
            val label = TextView(this).apply {
                text = if (alarm.enabled) "One-time alarm" else "Disabled"
                textSize = 12f
                setTextColor(android.graphics.Color.rgb(155, 155, 165))
            }
            info.addView(time); info.addView(label)
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val toggle = Switch(this).apply {
                isChecked = alarm.enabled
                setOnCheckedChangeListener { _, checked ->
                    val updated = alarm.copy(enabled = checked)
                    val all = AlarmStore.all(this@MainActivity).map { if (it.id == alarm.id) updated else it }
                    AlarmStore.save(this@MainActivity, all)
                    if (checked) AlarmScheduler.schedule(this@MainActivity, updated) else AlarmScheduler.cancel(this@MainActivity, alarm.id)
                    renderAlarms()
                }
            }
            row.addView(toggle)
            val delete = TextView(this).apply {
                text = "  ✕"
                textSize = 20f
                setPadding(10, 10, 4, 10)
                setTextColor(android.graphics.Color.rgb(230, 120, 120))
                setOnClickListener {
                    AlarmScheduler.cancel(this@MainActivity, alarm.id)
                    AlarmStore.save(this@MainActivity, AlarmStore.all(this@MainActivity).filterNot { it.id == alarm.id })
                    renderAlarms()
                }
            }
            row.addView(delete)
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
            list.addView(row, params)
        }
    }
}
