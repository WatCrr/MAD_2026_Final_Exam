package com.example.mad_2026_final_exam

import java.time.LocalDateTime

data class DayWeather(val time: LocalDateTime,
                      val minTemperature: Double,
                      val maxTemperature: Double) {

    override fun toString(): String {
        return "[time: $time," +
                "minTemperature: $minTemperature," +
                "maxTemperature: $maxTemperature]"
    }
}
