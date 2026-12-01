package com.wakeup.alarm

import android.app.Activity
import android.app.NotificationManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Bundle
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class RingingActivity : Activity() {
    private var player: MediaPlayer? = null
    private var alarmId: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alarmId = intent.getIntExtra("alarm_id", 1)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        window.statusBarColor = android.graphics.Color.rgb(10, 10, 12)
        window.navigationBarColor = android.graphics.Color.rgb(10, 10, 12)

        val label = intent.getStringExtra("label") ?: "WAKE UP!"
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
            setBackgroundColor(android.graphics.Color.rgb(10, 10, 12))
        }
        val brand = TextView(this).apply {
            text = "WAKEUP"
            textSize = 18f
            letterSpacing = .22f
            setTextColor(android.graphics.Color.rgb(170, 170, 180))
        }
        val heading = TextView(this).apply {
            text = label
            textSize = 34f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 12)
            setTextColor(android.graphics.Color.WHITE)
        }
        val time = TextView(this).apply {
            text = java.text.SimpleDateFormat("h:mm", java.util.Locale.getDefault()).format(java.util.Date())
            textSize = 64f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
        }
        val dismiss = Button(this).apply {
            text = "DISMISS"
            textSize = 16f
            isAllCaps = false
            setOnClickListener { stopAlarm() }
        }
        layout.addView(brand)
        layout.addView(heading)
        layout.addView(time)
        layout.addView(dismiss, LinearLayout.LayoutParams(-1, 64).apply { topMargin = 48 })
        setContentView(layout)
        startSound()
    }

    private fun startSound() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player = MediaPlayer().apply {
                setDataSource(this@RingingActivity, uri)
                isLooping = true
                setVolume(1f, 1f)
                prepare()
                start()
            }
        } catch (_: Exception) {}
    }

    private fun stopAlarm() {
        try { player?.stop(); player?.release() } catch (_: Exception) {}
        player = null
        try {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(alarmId)
            val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                (getSystemService(VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.cancel()
        } catch (_: Exception) {}
        finish()
    }

    override fun onDestroy() {
        try { player?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
}
