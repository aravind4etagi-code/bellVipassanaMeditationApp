package com.example.bellvipassana

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val intervalInput: EditText = findViewById(R.id.intervalInput)
        val startButton: Button = findViewById(R.id.startButton)
        val stopButton: Button = findViewById(R.id.stopButton)
        val silentModeCheck: CheckBox = findViewById(R.id.silentModeCheck)
        val fromTime: TimePicker = findViewById(R.id.fromTime)
        val toTime: TimePicker = findViewById(R.id.toTime)

        startButton.setOnClickListener {
            val interval = intervalInput.text.toString().toIntOrNull() ?: 10
            val silentOverride = silentModeCheck.isChecked
            val fromHour = fromTime.hour
            val fromMin = fromTime.minute
            val toHour = toTime.hour
            val toMin = toTime.minute

            val intent = Intent(this, BellService::class.java).apply {
                putExtra("interval", interval)
                putExtra("silentOverride", silentOverride)
                putExtra("fromHour", fromHour)
                putExtra("fromMin", fromMin)
                putExtra("toHour", toHour)
                putExtra("toMin", toMin)
            }
            startForegroundService(intent)
        }

        stopButton.setOnClickListener {
            stopService(Intent(this, BellService::class.java))
        }
    }
}
