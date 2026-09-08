package com.example.mad_2026_final_exam


import java.io.Serializable
import java.time.LocalDateTime


data class HourWeather(val time: LocalDateTime,
                       val temperature: Double,
                       val apparentTemperature: Double,
                       val windSpeed: Double) : Serializable {

    override fun toString(): String {
        return "[time: $time," +
                "temperature: $temperature," +
                "apparentTemperature: $apparentTemperature," +
                "windSpeed: $windSpeed]"
    }

}
