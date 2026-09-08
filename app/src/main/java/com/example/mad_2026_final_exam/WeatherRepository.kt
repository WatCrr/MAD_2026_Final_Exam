package com.example.mad_2026_final_exam

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.ZoneId

class WeatherRepository {
    suspend fun getWeather( latitude: Double, longitude: Double):
            Result<
                    Pair<Array<HourWeather>,
                         Array<DayWeather>>
                  > =
        withContext(Dispatchers.IO) {
            try {
                val timeZone = URLEncoder.encode(ZoneId.systemDefault().id, "UTF-8")

                val url =
                    "https://api.open-meteo.com/v1/forecast?" +
                            "latitude=$latitude" +
                            "&longitude=$longitude" +
                            "&daily=temperature_2m_min," +
                                "temperature_2m_max" +
                            "&hourly=temperature_2m," +
                                "apparent_temperature," +
                                "wind_speed_10m" +
                            "&timezone=$timeZone" +
                            "&forecast_days=14"
                val connection = URL(url).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"

                connection.connectTimeout = 5000 // Time allowed to establish the connection
                connection.readTimeout = 5000    // Time allowed to read the incoming data

                // Read the response stream.
                // The .use() block ensures that the BufferedReader (and underlying stream) is automatically
                val response = JSONObject( connection.inputStream
                    .bufferedReader()
                    .use(BufferedReader::readText) )

                connection.disconnect()

                // Parse the raw JSON string into a Kotlin object

                val hourlyForecast = response.getJSONObject("hourly")

                val timeArray = hourlyForecast.getJSONArray("time")
                val temperatureArray = hourlyForecast.getJSONArray("temperature_2m")
                val apparentTemperatureArray = hourlyForecast.getJSONArray("apparent_temperature")
                val windSpeedArray = hourlyForecast.getJSONArray("wind_speed_10m")

                val hourWeatherArray = Array(timeArray.length()) {
                    i: Int ->
                    HourWeather(
                        LocalDateTime.parse(timeArray.getString(i)),
                        temperatureArray.getDouble(i),
                        apparentTemperatureArray.getDouble(i),
                        windSpeedArray.getDouble(i))
                }

                val dailyForecast = response.getJSONObject("daily")

                val dateArray = dailyForecast.getJSONArray("time")
                val minTemperatureArray = dailyForecast.getJSONArray("temperature_2m_min")
                val maxTemperatureArray = dailyForecast.getJSONArray("temperature_2m_max")

                val dayWeatherArray = Array(dateArray.length()) {
                    i: Int ->
                    DayWeather(
                        LocalDate.parse(dateArray.getString(i)),
                        minTemperatureArray.getDouble(i),
                        maxTemperatureArray.getDouble(i))
                }



                // Wrap the successfully parsed object in a Kotlin Result.success and return it
                Result.success(Pair(hourWeatherArray, dayWeatherArray))

            } catch (e: Exception) {
                Result.failure(e)
            }
        }

}