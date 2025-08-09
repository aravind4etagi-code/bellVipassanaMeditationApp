package com.example.bellvipassana

import android.app.*
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.*
import androidx.core.app.NotificationCompat
import java.util.*

class BellService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var intervalMillis: Long = 0
    private var silentOverride = false
    private var fromTime = 0 to 0
    private var toTime = 0 to 0
    private var soundPlayer: MediaPlayer? = null

    private val ringTask = object : Runnable {
        override fun run() {
            val now = Calendar.getInstance()
            val nowMinOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val quietFrom = fromTime.first * 60 + fromTime.second
            val quietTo = toTime.first * 60 + toTime.second

            val inQuietHours = if (quietFrom < quietTo) {
                nowMinOfDay in quietFrom until quietTo
            } else { // spans midnight
                nowMinOfDay >= quietFrom || nowMinOfDay < quietTo
            }

            if (!inQuietHours) {
                playBell()
            }
            handler.postDelayed(this, intervalMillis)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intervalMillis = (intent?.getIntExtra("interval", 10) ?: 10) * 60_000L
        silentOverride = intent?.getBooleanExtra("silentOverride", false) ?: false
        fromTime = intent?.getIntExtra("fromHour", 0)!! to intent.getIntExtra("fromMin", 0)
        toTime = intent.getIntExtra("toHour", 0) to intent.getIntExtra("toMin", 0)

        if (soundPlayer == null) {
            soundPlayer = MediaPlayer.create(this, R.raw.bell)
        }
        if (silentOverride) {
            try {
                soundPlayer?.setAudioStreamType(AudioManager.STREAM_ALARM)
            } catch (e: Exception) {
            }
        }

        startForeground(1, createNotification())
        handler.post(ringTask)
        return START_STICKY
    }

    private fun playBell() {
        try {
            soundPlayer?.let {
                if (it.isPlaying) {
                    it.seekTo(0)
                }
                it.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(ringTask)
        try {
            soundPlayer?.release()
        } catch (ignored: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null

    private fun createNotification(): Notification {
        val channelId = "bell_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Bell Timer",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
        val pendingIntent: PendingIntent =
            PendingIntent.getActivity(
                this, 0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Bell Vipassana Running")
            .setContentText("Ringing every \$intervalMillis ms")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(pendingIntent)
            .build()
    }
}
