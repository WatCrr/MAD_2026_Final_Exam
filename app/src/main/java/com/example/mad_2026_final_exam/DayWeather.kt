package com.example.mad_2026_final_exam

import java.io.Serializable
import java.time.LocalDate

data class DayWeather(val time: LocalDate,
                      val minTemperature: Double,
                      val maxTemperature: Double) : Serializable{

    override fun toString(): String {
        return "[time: $time," +
                "minTemperature: $minTemperature," +
                "maxTemperature: $maxTemperature]"
    }
}
