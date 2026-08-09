package com.example.resistorcolorcalculator

import com.example.resistorcolorcalculator.R
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    // UI elements
    private lateinit var band1Spinner: Spinner
    private lateinit var band2Spinner: Spinner
    private lateinit var band3Spinner: Spinner
    private lateinit var band4Spinner: Spinner

    private lateinit var band1View: View
    private lateinit var band2View: View
    private lateinit var band3View: View
    private lateinit var band4View: View

    private lateinit var calculateButton: Button
    private lateinit var resultText: TextView

    // Resistor digit values
    private val colorValues = mapOf(
        "Black" to 0,
        "Brown" to 1,
        "Red" to 2,
        "Orange" to 3,
        "Yellow" to 4,
        "Green" to 5,
        "Blue" to 6,
        "Violet" to 7,
        "Grey" to 8,
        "White" to 9
    )

    // Tolerance values
    private val toleranceValues = mapOf(
        "Brown" to 1.0,
        "Red" to 2.0,
        "Green" to 0.5,
        "Blue" to 0.25,
        "Violet" to 0.1,
        "Grey" to 0.05,
        "Gold" to 5.0,
        "Silver" to 10.0
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load the XML layout
        setContentView(R.layout.activity_main)

        // Connect Kotlin variables to XML views
        initializeViews()

        // Setup dropdown menus
        setupSpinners()

        // Calculate when button is pressed
        calculateButton.setOnClickListener {
            calculateResistance()
        }
    }

    private fun initializeViews() {

        band1Spinner = findViewById(R.id.band1Spinner)
        band2Spinner = findViewById(R.id.band2Spinner)
        band3Spinner = findViewById(R.id.band3Spinner)
        band4Spinner = findViewById(R.id.band4Spinner)

        band1View = findViewById(R.id.band1)
        band2View = findViewById(R.id.band2)
        band3View = findViewById(R.id.band3)
        band4View = findViewById(R.id.band4)

        calculateButton = findViewById(R.id.calculateButton)
        resultText = findViewById(R.id.resultText)
    }

    private fun setupSpinners() {

        val colors = colorValues.keys.toList()
        val tolerances = toleranceValues.keys.toList()

        val colorAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            colors
        )

        val toleranceAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            tolerances
        )

        band1Spinner.adapter = colorAdapter
        band2Spinner.adapter = colorAdapter
        band3Spinner.adapter = colorAdapter
        band4Spinner.adapter = toleranceAdapter
    }

    private fun calculateResistance() {

        // Get selected colors
        val band1 = band1Spinner.selectedItem.toString()
        val band2 = band2Spinner.selectedItem.toString()
        val band3 = band3Spinner.selectedItem.toString()
        val band4 = band4Spinner.selectedItem.toString()

        // Get numerical values
        val firstDigit = colorValues[band1] ?: 0
        val secondDigit = colorValues[band2] ?: 0
        val multiplier = colorValues[band3] ?: 0

        val tolerance = toleranceValues[band4] ?: 5.0

        // Calculate resistance
        val resistance =
            (firstDigit * 10 + secondDigit) *
                    10.0.pow(multiplier.toDouble())

        // Calculate tolerance range
        val minimum = resistance * (1 - tolerance / 100)
        val maximum = resistance * (1 + tolerance / 100)

        // Display result
        resultText.text =
            "Resistance: ${formatResistance(resistance)}\n" +
                    "Tolerance: ±${formatNumber(tolerance)}%\n\n" +
                    "Range: ${formatResistance(minimum)} – ${formatResistance(maximum)}"

        // Update resistor visualization
        updateResistorColors(band1, band2, band3, band4)
    }

    private fun formatResistance(value: Double): String {

        return when {
            value >= 1_000_000 ->
                String.format("%.2f MΩ", value / 1_000_000)

            value >= 1_000 ->
                String.format("%.2f kΩ", value / 1_000)

            else ->
                String.format("%.0f Ω", value)
        }
    }

    private fun formatNumber(value: Double): String {

        return if (value % 1.0 == 0.0) {
            String.format("%.0f", value)
        } else {
            String.format("%.2f", value)
        }
    }

    private fun updateResistorColors(
        band1: String,
        band2: String,
        band3: String,
        band4: String
    ) {

        band1View.setBackgroundColor(getColorFromName(band1))
        band2View.setBackgroundColor(getColorFromName(band2))
        band3View.setBackgroundColor(getColorFromName(band3))
        band4View.setBackgroundColor(getColorFromName(band4))
    }

    private fun getColorFromName(colorName: String): Int {

        return when (colorName) {

            "Black" -> Color.BLACK
            "Brown" -> Color.rgb(121, 85, 72)
            "Red" -> Color.RED
            "Orange" -> Color.rgb(255, 152, 0)
            "Yellow" -> Color.YELLOW
            "Green" -> Color.GREEN
            "Blue" -> Color.BLUE
            "Violet" -> Color.rgb(156, 39, 176)
            "Grey" -> Color.GRAY
            "White" -> Color.WHITE

            "Gold" -> Color.rgb(255, 215, 0)
            "Silver" -> Color.rgb(192, 192, 192)

            else -> Color.BLACK
        }
    }
}