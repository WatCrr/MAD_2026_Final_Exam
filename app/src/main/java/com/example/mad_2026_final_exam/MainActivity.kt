package com.example.mad_2026_final_exam

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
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
                val result = weather.getWeather(44.8078,20.42294).getOrNull()
                if (result == null) {
                    println(null)
                }
                else {
                    for (hour in result.first) {
                        println(hour)
                    }
                    for (day in result.second) {
                        println(day)
                    }
                }
            }
        }

    }


}