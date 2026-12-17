
package com.marine.forecast.indianocean

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class PointForecastActivity : AppCompatActivity() {

    private val navy = Color.rgb(4, 23, 42)
    private val cyan = Color.rgb(0, 210, 225)
    private val white = Color.WHITE

    private lateinit var forecastContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showPointScreen()
    }

    private fun showPointScreen() {
        val scroll = ScrollView(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 30)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(navy, Color.rgb(7, 66, 91), navy)
            )
        }

        scroll.addView(root)

        addText(root, "📍 SINGLE POINT FORECAST", 24f, white, true)
        addSpace(root, 12)
        addText(root, "INDIAN OCEAN MARINE WEATHER", 13f, cyan, true)
        addSpace(root, 30)

        addText(root, "Enter Location Coordinates", 21f, white, true)
        addSpace(root, 18)

        val coordinateCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 20f
                setStroke(1, cyan)
            }
        }

        addText(coordinateCard, "LATITUDE", 14f, cyan, true)
        addSpace(coordinateCard, 8)

        val latitude = createInput("Enter latitude (e.g. 15.00)")
        coordinateCard.addView(latitude)

        addSpace(coordinateCard, 18)
        addText(coordinateCard, "LONGITUDE", 14f, cyan, true)
        addSpace(coordinateCard, 8)

        val longitude = createInput("Enter longitude (e.g. 70.00)")
        coordinateCard.addView(longitude)

        root.addView(coordinateCard)

        addSpace(root, 25)
        addText(root, "Forecast Models", 21f, white, true)
        addSpace(root, 15)

        addModelCard(root, "GFS", "Global Forecast System")
        addSpace(root, 12)
        addModelCard(root, "ECMWF", "European Centre Forecast Model")
        addSpace(root, 12)
        addModelCard(root, "METEOBLUE", "High-resolution weather forecast")

        addSpace(root, 25)

        val button = TextView(this).apply {
            text = "GENERATE POINT FORECAST  →"
            textSize = 16f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(navy)
            setPadding(15, 20, 15, 20)
            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 18f
            }
        }

        val statusView = TextView(this).apply {
            text = "Enter coordinates and generate your forecast."
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(10, 18, 10, 18)
        }

        root.addView(button)
        root.addView(statusView)

        addSpace(root, 22)
        addText(root, "5-DAY HOURLY MARINE FORECAST", 14f, cyan, true)
        addSpace(root, 10)

        addText(
            root,
            "Wind • Gust • Waves • Swell • Rain • Clouds • Sea State",
            13f, Color.LTGRAY, false
        )

        forecastContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(forecastContainer)

        setContentView(scroll)

        button.setOnClickListener {
            val lat = latitude.text.toString().trim().toDoubleOrNull()
            val lon = longitude.text.toString().trim().toDoubleOrNull()

            if (lat == null || lon == null ||
                lat !in -90.0..90.0 ||
                lon !in -180.0..180.0
            ) {
                statusView.text = "Please enter valid latitude and longitude."
                return@setOnClickListener
            }

            button.isEnabled = false
            statusView.text = "Downloading live GFS and ECMWF data..."

            Thread {
                try {
                    val data = MarineDataRepository().fetchAll(lat, lon)

                    runOnUiThread {
                        forecastContainer.removeAllViews()

                        statusView.text =
                            "Live forecast received for $lat°, $lon°"

                        showWindForecast(forecastContainer, data)
                        showWaveForecast(forecastContainer, data)

                        button.isEnabled = true
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        statusView.text =
                            "FORECAST DOWNLOAD FAILED\n\n" +
                            (e.message ?: "Check your internet connection.")

                        button.isEnabled = true
                    }
                }
            }.start()
        }
    }

    private fun compassDirection(degrees: Double): String {
        val directions = listOf(
            "N", "NNE", "NE", "ENE",
            "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW",
            "W", "WNW", "NW", "NNW"
        )

        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val index = ((normalized + 11.25) / 22.5).toInt() % 16
        return directions[index]
    }

    private fun numberValue(
        array: JSONArray?,
        index: Int
    ): String {
        if (array == null ||
            index >= array.length() ||
            array.isNull(index)
        ) {
            return "N/A"
        }

        val number = array.optDouble(index, Double.NaN)

        return if (number.isNaN()) "N/A"
        else String.format(Locale.US, "%.1f", number)
    }

    private fun directionValue(
        array: JSONArray?,
        index: Int
    ): String {
        if (array == null ||
            index >= array.length() ||
            array.isNull(index)
        ) {
            return "N/A"
        }

        val degrees = array.optDouble(index, Double.NaN)

        return if (degrees.isNaN()) {
            "N/A"
        } else {
            "${degrees.toInt()}° ${compassDirection(degrees)}"
        }
    }

    private fun addForecastTable(
        parent: LinearLayout,
        heading: String,
        content: String
    ) {
        addSpace(parent, 22)
        addText(parent, heading, 19f, cyan, true)
        addSpace(parent, 10)

        val table = TextView(this).apply {
            text = content
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(white)
            setPadding(12, 15, 12, 15)
            background = GradientDrawable().apply {
                setColor(Color.rgb(5, 38, 57))
                cornerRadius = 12f
            }
        }

        val horizontal = HorizontalScrollView(this).apply {
            isFillViewport = false
            addView(table)
        }

        parent.addView(horizontal)
    }

    private fun showWindForecast(
        root: LinearLayout,
        data: Map<String, JSONObject>
    ) {
        val gfs = data["GFS_WEATHER"]?.optJSONObject("hourly")
        val ecmwf = data["ECMWF_WEATHER"]?.optJSONObject("hourly")

        val times = gfs?.optJSONArray("time")

        val gfsSpeed = gfs?.optJSONArray("wind_speed_10m")
        val gfsDirection = gfs?.optJSONArray("wind_direction_10m")
        val gfsGust = gfs?.optJSONArray("wind_gusts_10m")

        val ecmwfSpeed = ecmwf?.optJSONArray("wind_speed_10m")
        val ecmwfDirection = ecmwf?.optJSONArray("wind_direction_10m")
        val ecmwfGust = ecmwf?.optJSONArray("wind_gusts_10m")

        val output = StringBuilder()

        output.append(
            "TIME       GFS SPEED/DIR/GUST       ECMWF SPEED/DIR/GUST\n"
        )
        output.append(
            "---------------------------------------------------------------\n"
        )

        val count = times?.length() ?: 0

        for (i in 0 until count) {
            val time = times?.optString(i, "--") ?: "--"

            output.append(
                String.format(
                    Locale.US,
                    "%-16s %-24s %-24s\n",
                    time.replace("T", " "),
                    "${numberValue(gfsSpeed, i)}/${directionValue(gfsDirection, i)}/${numberValue(gfsGust, i)}",
                    "${numberValue(ecmwfSpeed, i)}/${directionValue(ecmwfDirection, i)}/${numberValue(ecmwfGust, i)}"
                )
            )
        }

        addForecastTable(
            root,
            "WIND FORECAST — KNOTS",
            output.toString()
        )
    }

    private fun showWaveForecast(
        root: LinearLayout,
        data: Map<String, JSONObject>
    ) {
        val gfs = data["GFS_WAVES"]?.optJSONObject("hourly")
        val ecmwf = data["ECMWF_WAVES"]?.optJSONObject("hourly")

        val times = gfs?.optJSONArray("time")

        fun buildTable(
            heading: String,
            heightName: String,
            directionName: String,
            periodName: String
        ) {
            val gfsHeight = gfs?.optJSONArray(heightName)
            val gfsDirection = gfs?.optJSONArray(directionName)
            val gfsPeriod = gfs?.optJSONArray(periodName)

            val ecmwfHeight = ecmwf?.optJSONArray(heightName)
            val ecmwfDirection = ecmwf?.optJSONArray(directionName)
            val ecmwfPeriod = ecmwf?.optJSONArray(periodName)

            val output = StringBuilder()

            output.append(
                "TIME       GFS HEIGHT/DIR/PERIOD       ECMWF HEIGHT/DIR/PERIOD\n"
            )
            output.append(
                "---------------------------------------------------------------------\n"
            )

            val count = times?.length() ?: 0

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"

                output.append(
                    String.format(
                        Locale.US,
                        "%-16s %-27s %-27s\n",
                        time.replace("T", " "),
                        "${numberValue(gfsHeight, i)}/${directionValue(gfsDirection, i)}/${numberValue(gfsPeriod, i)}",
                        "${numberValue(ecmwfHeight, i)}/${directionValue(ecmwfDirection, i)}/${numberValue(ecmwfPeriod, i)}"
                    )
                )
            }

            addForecastTable(root, heading, output.toString())
        }

        buildTable(
            "SIGNIFICANT WAVE FORECAST",
            "wave_height",
            "wave_direction",
            "wave_period"
        )

        buildTable(
            "WIND WAVE FORECAST",
            "wind_wave_height",
            "wind_wave_direction",
            "wind_wave_period"
        )

        buildTable(
            "PRIMARY SWELL FORECAST",
            "swell_wave_height",
            "swell_wave_direction",
            "swell_wave_period"
        )

        buildTable(
            "SECONDARY SWELL FORECAST",
            "secondary_swell_wave_height",
            "secondary_swell_wave_direction",
            "secondary_swell_wave_period"
        )

        addSpace(root, 8)

        addText(
            root,
            "Height: metres | Direction: degrees + compass | Period: seconds",
            11f,
            Color.LTGRAY,
            false
        )
    }

    private fun addModelCard(
        parent: LinearLayout,
        model: String,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 15f
                setStroke(1, cyan)
            }
        }

        addText(card, model, 17f, cyan, true)
        addSpace(card, 5)
        addText(card, description, 13f, Color.LTGRAY, false)

        parent.addView(card)
    }

    private fun createInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 15f
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            setSingleLine(true)
            inputType = 8194
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.rgb(5, 38, 57))
                cornerRadius = 10f
                setStroke(1, Color.rgb(75, 145, 165))
            }
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }
        }

        parent.addView(view)
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }
}
