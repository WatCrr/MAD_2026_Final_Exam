package com.example.mad_2026_final_exam

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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

        val tempButton = findViewById<Button>(R.id.button)
        tempButton.setOnClickListener {
            val weather = WeatherRepository()
            lifecycleScope.launch(Dispatchers.IO) {
                println(weather.getWeather("https://api.open-meteo.com/v1/forecast?latitude=44.8078&longitude=20.42294&daily=temperature_2m_min,temperature_2m_max&hourly=temperature_2m,apparent_temperature,wind_speed_10m"))
            }
        }
    }


}