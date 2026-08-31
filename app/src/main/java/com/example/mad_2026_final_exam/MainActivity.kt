package com.example.mad_2026_final_exam

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.transition.Visibility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toSettingsButton = findViewById<Button>(R.id.settingsButton)
        toSettingsButton.setOnClickListener {
            val settingsIntent = Intent(this, SettingsActivity::class.java)
            startActivity(settingsIntent)
        }

        //TODO: Make automatic
        val tempButton = findViewById<Button>(R.id.button)
        tempButton.setOnClickListener {
            val weather = WeatherRepository()
            lifecycleScope.launch(Dispatchers.IO) {
                val result = weather.getWeather(44.8078,20.42294)
                if (result.isSuccess) {
                    val resultPair = result.getOrNull()
                    if (resultPair != null) {
                        lifecycleScope.launch(Dispatchers.Main) {
                            updateHourly(resultPair.first)
                        }
                    }
                }
                else {
                    println(result.exceptionOrNull())
                }
            }
        }

    }

    private fun updateHourly(hourWeather: Array<HourWeather>) {
        val now = LocalDateTime.now()

        //current
        //TODO: Replace with interpolation search
        val currentI = 0

        findViewById<TextView>(R.id.curTempView).text = "${hourWeather[currentI].temperature}°C"
        findViewById<TextView>(R.id.curAppTempView).text = "${hourWeather[currentI].apparentTemperature}°C"
        findViewById<TextView>(R.id.curWindView).text = "${hourWeather[currentI].windSpeed} km/h"

        for (i in (currentI + 1).rangeTo(min(currentI + 6,hourWeather.size - 1))) {
            val hourView = findViewById<TextView>(
                resources.getIdentifier("nextHourHour${i - currentI}", "id", packageName)
            )
            val temperatureView = findViewById<TextView>(
                resources.getIdentifier("nextHourTemp${i - currentI}", "id", packageName)
            )
            val windView = findViewById<TextView>(
                resources.getIdentifier("nextHourWind${i - currentI}", "id", packageName)
            )

            hourView.text = hourWeather[i].time.hour.toString()
            temperatureView.text = "${hourWeather[i].temperature}°C"
            windView.text = "${hourWeather[i].windSpeed} km/h"

            hourView.visibility = View.VISIBLE
            temperatureView.visibility = View.VISIBLE
            windView.visibility = View.VISIBLE
        }
    }


}