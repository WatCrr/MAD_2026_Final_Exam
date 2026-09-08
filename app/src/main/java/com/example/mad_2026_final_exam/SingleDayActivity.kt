package com.example.mad_2026_final_exam

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.FlexboxLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.ArrayList

class SingleDayActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_single_day)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dayData = intent.getSerializableExtra("dayData") as? ArrayList<HourWeather>
        if (dayData != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                val preferences = Preferences(this@SingleDayActivity)

                val impTemperature = preferences.impTemperatureFlow.first()
                val impWindSpeed = preferences.impSpeedFlow.first()

                lifecycleScope.launch(Dispatchers.Main) {
                    val inflater = LayoutInflater.from(this@SingleDayActivity)

                    val hoursBox = findViewById<FlexboxLayout>(R.id.hoursBox)
                    hoursBox.removeAllViews()

                    findViewById<TextView>(R.id.dayNameView).text =
                        "${dayData[0].time.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() }}, " +
                        "${dayData[0].time.dayOfMonth} of " +
                        "${dayData[0].time.month.name.lowercase().replaceFirstChar { it.titlecase() }}"
                    for (hourWeather in dayData) {
                        val hourColumn = inflater.inflate(R.layout.hour_column, hoursBox, false)

                        hourColumn.findViewById<TextView>(R.id.timeView).text = "${hourWeather.time.hour}:00"

                        if (impTemperature) {
                            hourColumn.findViewById<TextView>(R.id.tempView).text =
                                String.format("%.1f°F", hourWeather.temperature * 1.8 + 32)
                        }
                        else {
                            hourColumn.findViewById<TextView>(R.id.tempView).text =
                                String.format("%.1f°C", hourWeather.temperature)
                        }

                        if (impWindSpeed) {
                            hourColumn.findViewById<TextView>(R.id.windView).text =
                                String.format("%.1f mi/h", hourWeather.windSpeed * 0.62)
                        }
                        else {
                            hourColumn.findViewById<TextView>(R.id.windView).text =
                                String.format("%.1f km/h", hourWeather.windSpeed)
                        }

                        hoursBox.addView(hourColumn)
                    }

                }
            }

        }

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            finish()
        }

    }
}