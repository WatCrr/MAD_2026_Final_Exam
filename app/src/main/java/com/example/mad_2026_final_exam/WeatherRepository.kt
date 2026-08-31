package com.example.mad_2026_final_exam

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

class WeatherRepository {
    suspend fun getWeather(url: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"

                connection.connectTimeout = 5000 // Time allowed to establish the connection
                connection.readTimeout = 5000    // Time allowed to read the incoming data

                // Read the response stream.
                // The .use() block ensures that the BufferedReader (and underlying stream) is automatically
                val response = connection.inputStream
                    .bufferedReader()
                    .use(BufferedReader::readText)

                connection.disconnect()

                // Parse the raw JSON string into a Kotlin object
                // (assumes a static/companion 'fromJson' parsing method exists on the Pokemon class)
                // val forecast = Forecast.fromJson(response)

                // Wrap the successfully parsed object in a Kotlin Result.success and return it
                Result.success(response)

            } catch (e: Exception) {
                Result.failure(e)
            }
        }

}