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
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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

        val updateButton = findViewById<Button>(R.id.refreshButton)
        updateButton.setOnClickListener {
            updateWeather()
        }

    }

    override fun onStart() {
        super.onStart()
        val now = LocalDateTime.now()
        findViewById<TextView>(R.id.curDayNameVIew).text =
            "${now.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() }}, " +
            "${now.month.name.lowercase().replaceFirstChar { it.titlecase() }} ${now.dayOfMonth}"

        updateWeather()
    }

    private fun updateWeather() {
        lifecycleScope.launch(Dispatchers.Main) {

            val permissionCheck = ContextCompat.checkSelfPermission(this@MainActivity,
                Manifest.permission.ACCESS_FINE_LOCATION)
            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {

                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).
                addOnSuccessListener { location ->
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

                                        val hourWeather = resultPair.first
                                        val dayWeather = resultPair.second

                                        val inflater = LayoutInflater.from(this@MainActivity)

                                        //Current
                                        val currentHourI =
                                            Duration.between(hourWeather[0].time, LocalDateTime.now()).toHours().toInt()

                                        if (currentHourI < hourWeather.size) {

                                            if (impTemperature) {
                                                findViewById<TextView>(R.id.curTempView).text =
                                                    String.format(
                                                        "%.1f°F",
                                                        hourWeather[currentHourI].temperature * 1.8 + 32
                                                    )
                                                findViewById<TextView>(R.id.curAppTempView).text =
                                                    String.format(
                                                        "%.1f°F",
                                                        hourWeather[currentHourI].apparentTemperature * 1.8 + 32
                                                    )
                                            } else {
                                                findViewById<TextView>(R.id.curTempView).text =
                                                    String.format(
                                                        "%.1f°C",
                                                        hourWeather[currentHourI].temperature
                                                    )
                                                findViewById<TextView>(R.id.curAppTempView).text =
                                                    String.format(
                                                        "%.1f°C",
                                                        hourWeather[currentHourI].apparentTemperature
                                                    )
                                            }

                                            if (impWindSpeed) {
                                                findViewById<TextView>(R.id.curWindView).text =
                                                    String.format(
                                                        "%.1f mi/h",
                                                        hourWeather[currentHourI].windSpeed * 0.62
                                                    )
                                            } else {
                                                findViewById<TextView>(R.id.curWindView).text =
                                                    String.format(
                                                        "%.1f km/h",
                                                        hourWeather[currentHourI].windSpeed
                                                    )
                                            }

                                            //Hourly
                                            val hourlyView = findViewById<LinearLayout>(R.id.hourlyView)
                                            hourlyView.removeAllViews()

                                            for (i in (currentHourI + 1).rangeTo(
                                                min(
                                                    currentHourI + 5,
                                                    hourWeather.size - 1
                                                )
                                            )) {

                                                val hourColumn = inflater.inflate(R.layout.hour_column, hourlyView, false)

                                                hourColumn.findViewById<TextView>(R.id.timeView).text = "${hourWeather[i].time.hour}:00"

                                                if (impTemperature) {
                                                    hourColumn.findViewById<TextView>(R.id.tempView).text =
                                                        String.format("%.1f°F", hourWeather[i].temperature * 1.8 + 32)
                                                }
                                                else {
                                                    hourColumn.findViewById<TextView>(R.id.tempView).text =
                                                        String.format("%.1f°C", hourWeather[i].temperature)
                                                }

                                                if (impWindSpeed) {
                                                    hourColumn.findViewById<TextView>(R.id.windView).text =
                                                        String.format("%.1f mi/h", hourWeather[i].windSpeed * 0.62)
                                                }
                                                else {
                                                    hourColumn.findViewById<TextView>(R.id.windView).text =
                                                        String.format("%.1f km/h", hourWeather[i].windSpeed)
                                                }

                                                hourlyView.addView(hourColumn)

                                                /*
                                                val hourView = findViewById<TextView>(
                                                    resources.getIdentifier(
                                                        "nextHourHour${i - currentHourI}",
                                                        "id",
                                                        packageName
                                                    )
                                                )
                                                val temperatureView = findViewById<TextView>(
                                                    resources.getIdentifier(
                                                        "nextHourTemp${i - currentHourI}",
                                                        "id",
                                                        packageName
                                                    )
                                                )
                                                val windView = findViewById<TextView>(
                                                    resources.getIdentifier(
                                                        "nextHourWind${i - currentHourI}",
                                                        "id",
                                                        packageName
                                                    )
                                                )


                                                hourView.text = "${hourWeather[i].time.hour}:00"
                                                if (impTemperature) {
                                                    temperatureView.text =
                                                        String.format(
                                                            "%.1f°F",
                                                            hourWeather[i].temperature * 1.8 + 32
                                                        )
                                                } else {
                                                    temperatureView.text =
                                                        String.format(
                                                            "%.1f°C",
                                                            hourWeather[i].temperature
                                                        )
                                                }

                                                if (impWindSpeed) {
                                                    windView.text =
                                                        String.format(
                                                            "%.1f mi/h",
                                                            hourWeather[i].windSpeed * 0.62
                                                        )
                                                } else {
                                                    windView.text =
                                                        String.format(
                                                            "%.1f km/h",
                                                            hourWeather[i].windSpeed
                                                        )
                                                }

                                                hourView.visibility = View.VISIBLE
                                                temperatureView.visibility = View.VISIBLE
                                                windView.visibility = View.VISIBLE

                                                 */
                                            }

                                            //Daily

                                            val dayWeatherTable =
                                                findViewById<TableLayout>(R.id.dayWeatherTable)
                                            dayWeatherTable.removeAllViews()

                                            val currentDayI = ChronoUnit.DAYS.between(
                                                dayWeather[0].time,
                                                LocalDate.now()
                                            ).toInt()
                                            for (i in currentDayI.rangeTo(
                                                min(
                                                    currentDayI + daysToShow - 1,
                                                    dayWeather.size - 1
                                                )
                                            )) {
                                                val dayWeatherRow = inflater.inflate(
                                                    R.layout.day_weather_row,
                                                    dayWeatherTable,
                                                    false
                                                )

                                                dayWeatherRow.findViewById<Button>(R.id.dayName).text =
                                                    "${dayWeather[i].time.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() }}, " +
                                                    "${dayWeather[i].time.month.name.lowercase().replaceFirstChar { it.titlecase() }} " +
                                                    "${dayWeather[i].time.dayOfMonth}"

                                                if (impTemperature) {
                                                    dayWeatherRow.findViewById<TextView>(R.id.dayMinTemp).text =
                                                        String.format(
                                                            "%.1f°F",
                                                            dayWeather[i].minTemperature * 1.8 + 32
                                                        )
                                                    dayWeatherRow.findViewById<TextView>(R.id.dayMaxTemp).text =
                                                        String.format(
                                                            "%.1f°F",
                                                            dayWeather[i].maxTemperature * 1.8 + 32
                                                        )
                                                } else {
                                                    dayWeatherRow.findViewById<TextView>(R.id.dayMinTemp).text =
                                                        String.format(
                                                            "%.1f°C",
                                                            dayWeather[i].minTemperature
                                                        )
                                                    dayWeatherRow.findViewById<TextView>(R.id.dayMaxTemp).text =
                                                        String.format(
                                                            "%.1f°C",
                                                            dayWeather[i].maxTemperature
                                                        )
                                                }

                                                dayWeatherRow.findViewById<Button>(R.id.dayName).setOnClickListener {
                                                    if (i * 24 < hourWeather.size && i * 24 + 24 <= hourWeather.size) {
                                                        val singleDayActivityIntent = Intent(
                                                            this@MainActivity,
                                                            SingleDayActivity::class.java
                                                        )
                                                        singleDayActivityIntent.putExtra("dayData",
                                                            ArrayList(
                                                                hourWeather.slice(
                                                                    (i * 24).until(
                                                                        i * 24 + 24
                                                                    )
                                                                )
                                                            )
                                                        )

                                                        startActivity(singleDayActivityIntent)
                                                    }
                                                    else {
                                                        Toast.makeText(this@MainActivity, "Not enough data to display",
                                                            Toast.LENGTH_LONG).show()
                                                    }
                                                }

                                                dayWeatherTable.addView(dayWeatherRow)
                                            }
                                        }
                                        else {
                                            println(hourWeather)
                                            println(dayWeather)

                                            lifecycleScope.launch(Dispatchers.Main) {
                                                Toast.makeText(
                                                    this@MainActivity, "Not enough data to display",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                    }
                                }

                            } else {
                                println(resultWeather.exceptionOrNull())

                                lifecycleScope.launch(Dispatchers.Main) {
                                    Toast.makeText(this@MainActivity, "Failed to get weather",
                                        Toast.LENGTH_LONG).show()
                                }
                            }
                        }

                    } else {
                        println("Location is null")

                        Toast.makeText(this@MainActivity,
                            "Please, check if your geolocation is working properly",
                            Toast.LENGTH_LONG).show()
                    }
                }.addOnFailureListener { exception ->
                    Toast.makeText(this@MainActivity, "Failed to get location: ${exception.message}",
                        Toast.LENGTH_LONG).show()

                    println("Failed to get location: ${exception.message}")
                }

            }
            else if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                val dialogBuilder = AlertDialog.Builder(this@MainActivity)
                dialogBuilder.setTitle("Geolocation")
                dialogBuilder.setMessage("This app needs access to geolocation to show weather relevant for you")

                dialogBuilder.setPositiveButton("Proceed", { dialog, _ ->
                    dialog.dismiss()
                    requestPermissions(arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ), 1)
                })

                dialogBuilder.setNegativeButton("Cancel", { dialog, _ ->
                    dialog.dismiss()
                })

                dialogBuilder.show()
            }
            else {
                requestPermissions(arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ), 1)
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1) {
           if ((grantResults.isNotEmpty() &&
                       grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
               updateWeather()
           }
       }
    }

}