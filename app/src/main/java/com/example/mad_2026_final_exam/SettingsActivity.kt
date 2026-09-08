package com.example.mad_2026_final_exam

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.NumberPicker
import android.widget.RadioButton
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val preferences = Preferences(this)

        val daysPicker = findViewById<NumberPicker>(R.id.forecastDaysPicker)
        daysPicker.minValue = 1
        daysPicker.maxValue = 14

        val fahrenheitRadioButton = findViewById<RadioButton>(R.id.fahrenheitRadioButton)
        val celsiusRadioButton = findViewById<RadioButton>(R.id.celsiusRadioButton)

        val milesRadioButton = findViewById<RadioButton>(R.id.milesRadioButton)
        val kilometersRadioButton = findViewById<RadioButton>(R.id.kilometersRadioButton)

        lifecycleScope.launch {
            daysPicker.value = preferences.daysToShowFlow.first()

            if (preferences.impTemperatureFlow.first()) {
                fahrenheitRadioButton.isChecked = true
                celsiusRadioButton.isChecked = false
            }
            else {
                fahrenheitRadioButton.isChecked = false
                celsiusRadioButton.isChecked = true
            }

            if (preferences.impSpeedFlow.first()) {
                milesRadioButton.isChecked = true
                kilometersRadioButton.isChecked = false
            }
            else {
                milesRadioButton.isChecked = false
                kilometersRadioButton.isChecked = true
            }
        }

        val cancelButton = findViewById<Button>(R.id.cancelButton)
        cancelButton.setOnClickListener {
            finish()
        }

        val saveButton = findViewById<Button>(R.id.saveButton)
        saveButton.setOnClickListener {
            val impTemperature = fahrenheitRadioButton.isChecked
            val impSpeed = milesRadioButton.isChecked
            val daysToShow = daysPicker.value

            lifecycleScope.launch {
                preferences.storePreferences(impTemperature, impSpeed, daysToShow)
                finish()
            }
        }
    }
}