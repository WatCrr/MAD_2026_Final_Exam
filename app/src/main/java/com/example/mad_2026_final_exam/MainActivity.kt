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
import android.view.LayoutInflater
import android.view.View
import android.widget.TableLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.Duration
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.String
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var preferences: Preferences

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
        preferences = Preferences(this)

        //
        val updateButton = findViewById<Button>(R.id.button)
        updateButton.setOnClickListener {
            updateWeather()
        }

    }

    override fun onStart() {
        super.onStart()

        updateWeather()
    }

    private fun updateWeather() {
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
                                        val impTemperature = preferences.impTemperatureFlow.first()
                                        val impWindSpeed = preferences.impSpeedFlow.first()
                                        val daysToShow = preferences.daysToShowFlow.first()

                                        updateHourly(resultPair.first, impTemperature, impWindSpeed)
                                        updateDaily(resultPair.second, impTemperature, daysToShow)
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

    private fun updateHourly(hourWeather: Array<HourWeather>, impTemperature: Boolean, impWindSpeed: Boolean) {


        val currentI = Duration.between(hourWeather[0].time, LocalDateTime.now()).toHours().toInt()

        if (impTemperature) {
            findViewById<TextView>(R.id.curTempView).text =
                String.format("%.1f°F", hourWeather[currentI].temperature * 1.8 + 32)
            findViewById<TextView>(R.id.curAppTempView).text =
                String.format("%.1f°F", hourWeather[currentI].apparentTemperature * 1.8 + 32)
        }
        else {
            findViewById<TextView>(R.id.curTempView).text =
                String.format("%.1f°C", hourWeather[currentI].temperature)
            findViewById<TextView>(R.id.curAppTempView).text =
                String.format("%.1f°C", hourWeather[currentI].apparentTemperature)
        }

        if (impWindSpeed) {
            findViewById<TextView>(R.id.curWindView).text =
                String.format("%.1f mi/h", hourWeather[currentI].windSpeed * 0.62)
        }
        else {
            findViewById<TextView>(R.id.curWindView).text =
                String.format("%.1f km/h", hourWeather[currentI].windSpeed)
        }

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
            if (impTemperature) {
                temperatureView.text = String.format("%.1f°F", hourWeather[i].temperature * 1.8 + 32)
            }
            else {
                temperatureView.text = String.format("%.1f°C", hourWeather[i].temperature)
            }

            if (impWindSpeed) {
                windView.text = String.format("%.1f mi/h", hourWeather[i].windSpeed * 0.62)
            }
            else {
                windView.text = String.format("%.1f km/h", hourWeather[i].windSpeed)
            }

            hourView.visibility = View.VISIBLE
            temperatureView.visibility = View.VISIBLE
            windView.visibility = View.VISIBLE
        }
    }

    private fun updateDaily(dayWeather: Array<DayWeather>, impTemperature: Boolean, daysToShow: Int) {
        val dayWeatherTable = findViewById<TableLayout>(R.id.dayWeatherTable)
        dayWeatherTable.removeAllViews()

        val inflater = LayoutInflater.from(this)

        val currentI = ChronoUnit.DAYS.between(dayWeather[0].time, LocalDate.now()).toInt()
        for (i in currentI.rangeTo(min(currentI + daysToShow, dayWeather.size - 1))) {
            val dayWeatherRow = inflater.inflate(R.layout.day_weather_row, dayWeatherTable, false)

            dayWeatherRow.findViewById<TextView>(R.id.dayName).text = dayWeather[i].time.dayOfWeek.name

            if (impTemperature) {
                dayWeatherRow.findViewById<TextView>(R.id.dayMinTemp).text =
                    String.format("%.1f°F", dayWeather[i].minTemperature * 1.8 + 32)
                dayWeatherRow.findViewById<TextView>(R.id.dayMaxTemp).text =
                    String.format("%.1f°F", dayWeather[i].maxTemperature * 1.8 + 32)
            }
            else {
                dayWeatherRow.findViewById<TextView>(R.id.dayMinTemp).text = String.format("%.1f°C", dayWeather[i].minTemperature)
                dayWeatherRow.findViewById<TextView>(R.id.dayMaxTemp).text = String.format("%.1f°C", dayWeather[i].maxTemperature)
            }

            dayWeatherTable.addView(dayWeatherRow)
        }
    }

}