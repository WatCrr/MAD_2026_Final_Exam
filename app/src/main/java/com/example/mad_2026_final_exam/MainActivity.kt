package com.example.mad_2026_final_exam

import android.Manifest
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.view.LayoutInflater
import android.view.View
import android.widget.TableLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.Duration
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient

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

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        //TODO: Make automatic
        val tempButton = findViewById<Button>(R.id.button)
        tempButton.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {

                val permissionCheck = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION)
                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {

                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                            if (location != null) {

                                lifecycleScope.launch(Dispatchers.IO) {
                                    val resultWeather = WeatherRepository().getWeather(location.latitude, location.longitude)
                                    if (resultWeather.isSuccess) {
                                        val resultPair = resultWeather.getOrNull()
                                        if (resultPair != null) {
                                            lifecycleScope.launch(Dispatchers.Main) {
                                                updateHourly(resultPair.first)
                                                updateDaily(resultPair.second)
                                            }
                                        }
                                    } else {
                                        println(resultWeather.exceptionOrNull())
                                    }
                                }

                            } else {
                                println("Location is null")
                            }
                        }.addOnFailureListener { exception ->
                            println("Failed to get location: ${exception.message}")
                        }

                }
                //TODO: ELSE
            }
        }

    }

    private fun updateHourly(hourWeather: Array<HourWeather>) {
        val currentI = Duration.between(hourWeather[0].time, LocalDateTime.now()).toHours().toInt()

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
            windView.text = "${hourWeather[i].windSpeed}km/h"

            hourView.visibility = View.VISIBLE
            temperatureView.visibility = View.VISIBLE
            windView.visibility = View.VISIBLE
        }
    }

    private fun updateDaily(dayWeather: Array<DayWeather>) {
        val dayWeatherTable = findViewById<TableLayout>(R.id.dayWeatherTable)
        dayWeatherTable.removeAllViews()

        val inflater = LayoutInflater.from(this)

        val currentI = ChronoUnit.DAYS.between(dayWeather[0].time, LocalDate.now()).toInt()
        for (i in currentI.rangeTo(min(currentI + 7, dayWeather.size - 1))) {
            val dayWeatherRow = inflater.inflate(R.layout.day_weather_row, dayWeatherTable, false)

            dayWeatherRow.findViewById<TextView>(R.id.dayName).text = dayWeather[i].time.dayOfWeek.name
            dayWeatherRow.findViewById<TextView>(R.id.dayMinTemp).text = "${dayWeather[i].minTemperature}°C"
            dayWeatherRow.findViewById<TextView>(R.id.dayMaxTemp).text = "${dayWeather[i].maxTemperature}°C"

            dayWeatherTable.addView(dayWeatherRow)
        }
    }


}