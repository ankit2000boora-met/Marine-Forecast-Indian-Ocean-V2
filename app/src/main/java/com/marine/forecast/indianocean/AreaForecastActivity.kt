
package com.marine.forecast.indianocean

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.Executors

class AreaForecastActivity : AppCompatActivity() {

    private val navy = Color.rgb(4, 23, 42)
    private val cyan = Color.rgb(0, 210, 225)
    private val white = Color.WHITE

    private val coordinateFields = mutableListOf<Pair<EditText, EditText>>()

    private lateinit var forecastContainer: LinearLayout
    private lateinit var statusView: TextView
    private lateinit var generateButton: TextView

    private data class WaveType(
        val title: String,
        val height: String,
        val direction: String,
        val period: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showAreaScreen()
    }

    private fun showAreaScreen() {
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

        addText(root, "🌊 AREA FORECAST", 25f, white, true)
        addSpace(root, 10)
        addText(root, "INDIAN OCEAN MARINE WEATHER", 13f, cyan, true)
        addSpace(root, 25)

        addText(root, "Select Your Forecast Area", 21f, white, true)
        addSpace(root, 8)

        addText(
            root,
            "Enter the four corner coordinates of your selected area.",
            14f, Color.LTGRAY, false
        )

        addSpace(root, 10)

        addText(
            root,
            "NW = top left | NE = top right\nSW = bottom left | SE = bottom right",
            12f, cyan, false
        )

        addSpace(root, 22)
        coordinateFields.clear()

        addCoordinateCard(root, "NORTH-WEST (NW)")
        addSpace(root, 15)
        addCoordinateCard(root, "NORTH-EAST (NE)")
        addSpace(root, 15)
        addCoordinateCard(root, "SOUTH-EAST (SE)")
        addSpace(root, 15)
        addCoordinateCard(root, "SOUTH-WEST (SW)")
        addSpace(root, 25)

        generateButton = TextView(this).apply {
            text = "GENERATE AREA FORECAST  →"
            textSize = 17f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(navy)
            setPadding(15, 20, 15, 20)
            background = GradientDrawable().apply {
                setColor(cyan)
                cornerRadius = 18f
            }
        }

        root.addView(
            generateButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        statusView = TextView(this).apply {
            text = "Enter four coordinates to begin."
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(10, 18, 10, 18)
        }

        root.addView(statusView)
        addSpace(root, 15)

        addText(root, "5-DAY HOURLY AREA FORECAST", 16f, cyan, true)
        addSpace(root, 8)

        addText(
            root,
            "GFS • ECMWF • Wind • Waves • Swell • Rain • Clouds • Visibility • Sea State",
            12f, Color.LTGRAY, false
        )

        forecastContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(forecastContainer)
        setContentView(scroll)

        generateButton.setOnClickListener {
            generateAreaForecast()
        }
    }

    private fun addCoordinateCard(parent: LinearLayout, heading: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 17, 17, 17)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 18f
                setStroke(1, cyan)
            }
            elevation = 5f
        }

        addText(card, heading, 16f, cyan, true)
        addSpace(card, 12)

        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val latitude = createInput("Latitude")
        val longitude = createInput("Longitude")

        fields.addView(
            latitude,
            LinearLayout.LayoutParams(0, 55, 1f).apply {
                marginEnd = 8
            }
        )

        fields.addView(
            longitude,
            LinearLayout.LayoutParams(0, 55, 1f).apply {
                marginStart = 8
            }
        )

        card.addView(fields)
        parent.addView(card)
        coordinateFields.add(Pair(latitude, longitude))
    }

    private fun createInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 15f
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            inputType =
                InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL or
                InputType.TYPE_NUMBER_FLAG_SIGNED
            setSingleLine(true)
            setPadding(12, 5, 12, 5)
            background = GradientDrawable().apply {
                setColor(Color.rgb(4, 35, 53))
                cornerRadius = 10f
                setStroke(1, Color.GRAY)
            }
        }
    }

    private fun generateAreaForecast() {
        val coordinates = coordinateFields.map { pair ->
            val lat = pair.first.text.toString().trim().toDoubleOrNull()
            val lon = pair.second.text.toString().trim().toDoubleOrNull()

            if (lat == null || lon == null ||
                lat !in -90.0..90.0 ||
                lon !in -180.0..180.0
            ) {
                null
            } else {
                Pair(lat, lon)
            }
        }

        if (coordinates.any { it == null }) {
            statusView.text =
                "Please enter valid latitude and longitude in all four corners."
            return
        }

        val nw = coordinates[0]!!
        val ne = coordinates[1]!!
        val se = coordinates[2]!!
        val sw = coordinates[3]!!

        if (nw.first <= sw.first ||
            ne.first <= se.first ||
            nw.second >= ne.second ||
            sw.second >= se.second
        ) {
            statusView.text =
                "Invalid area boundary.\nCheck NW, NE, SE and SW coordinate positions."
            return
        }

        val centre = Pair(
            (nw.first + ne.first + se.first + sw.first) / 4.0,
            (nw.second + ne.second + se.second + sw.second) / 4.0
        )

        val samplePoints = listOf(nw, ne, se, sw, centre)

        forecastContainer.removeAllViews()
        generateButton.isEnabled = false
        generateButton.alpha = 0.5f

        statusView.text =
            "Downloading live forecasts from 5 area locations...\nPlease wait."

        Thread {
            try {
                val executor = Executors.newFixedThreadPool(5)

                val results = try {
                    val futures = samplePoints.map { point ->
                        executor.submit<Map<String, JSONObject>> {
                            MarineDataRepository().fetchAll(
                                point.first,
                                point.second
                            )
                        }
                    }

                    futures.map { it.get() }
                } finally {
                    executor.shutdownNow()
                }

                runOnUiThread {
                    forecastContainer.removeAllViews()

                    statusView.text =
                        "AREA FORECAST RECEIVED SUCCESSFULLY\n" +
                        "5 sampling locations • Centre: " +
                        String.format(
                            Locale.US,
                            "%.3f°, %.3f°",
                            centre.first,
                            centre.second
                        )

                    showAreaSummary(forecastContainer)
                    showAreaWeather(forecastContainer, results)
                    showAreaMarine(forecastContainer, results)

                    generateButton.isEnabled = true
                    generateButton.alpha = 1f
                }

            } catch (e: Exception) {
                runOnUiThread {
                    statusView.text =
                        "AREA FORECAST DOWNLOAD FAILED\n\n" +
                        (e.cause?.message ?: e.message
                        ?: "Check internet connection.")

                    generateButton.isEnabled = true
                    generateButton.alpha = 1f
                }
            }
        }.start()
    }

    private fun getArray(
        samples: List<Map<String, JSONObject>>,
        dataKey: String,
        variable: String
    ): List<JSONArray?> {
        return samples.map { sample ->
            sample[dataKey]
                ?.optJSONObject("hourly")
                ?.optJSONArray(variable)
        }
    }

    private fun getValues(
        samples: List<Map<String, JSONObject>>,
        dataKey: String,
        variable: String,
        index: Int
    ): List<Double> {
        val result = mutableListOf<Double>()

        for (array in getArray(samples, dataKey, variable)) {
            if (array != null &&
                index < array.length() &&
                !array.isNull(index)
            ) {
                val value = array.optDouble(index, Double.NaN)
                if (value.isFinite()) result.add(value)
            }
        }

        return result
    }

    private fun average(values: List<Double>): Double? {
        return if (values.isEmpty()) null else values.average()
    }

    private fun rangeText(values: List<Double>): String {
        if (values.isEmpty()) return "N/A"

        return String.format(
            Locale.US,
            "%.1f [%.1f-%.1f]",
            values.average(),
            values.minOrNull()!!,
            values.maxOrNull()!!
        )
    }

    private fun directionMean(values: List<Double>): String {
        if (values.isEmpty()) return "N/A"

        var x = 0.0
        var y = 0.0

        for (angle in values) {
            val radians = Math.toRadians(angle)
            x += kotlin.math.cos(radians)
            y += kotlin.math.sin(radians)
        }

        if (kotlin.math.abs(x) < 0.000001 &&
            kotlin.math.abs(y) < 0.000001
        ) {
            return "Variable"
        }

        val degrees =
            (Math.toDegrees(kotlin.math.atan2(y, x)) + 360.0) % 360.0

        val directions = listOf(
            "N", "NNE", "NE", "ENE",
            "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW",
            "W", "WNW", "NW", "NNW"
        )

        val index = ((degrees + 11.25) / 22.5).toInt() % 16

        return String.format(
            Locale.US,
            "%.0f° %s",
            degrees,
            directions[index]
        )
    }

    private fun visibilityText(values: List<Double>): String {
        if (values.isEmpty()) return "N/A"
        return rangeText(values.map { it / 1000.0 })
    }

    private fun seaState(height: Double?): String {
        if (height == null) return "N/A"

        return when {
            height < 0.1 -> "0 Calm"
            height < 0.5 -> "2 Smooth"
            height < 1.25 -> "3 Slight"
            height < 2.5 -> "4 Moderate"
            height < 4.0 -> "5 Rough"
            height < 6.0 -> "6 Very Rough"
            height < 9.0 -> "7 High"
            height < 14.0 -> "8 Very High"
            else -> "9 Phenomenal"
        }
    }

    private fun showAreaSummary(root: LinearLayout) {
        addSpace(root, 22)
        addText(root, "AREA SAMPLING INFORMATION", 19f, cyan, true)
        addSpace(root, 10)

        val details = """
Sampling method: 5 locations
1. North-West corner
2. North-East corner
3. South-East corner
4. South-West corner
5. Geographical centre

Area values use available sample data.
Average and minimum-maximum ranges are shown.
Directions use circular averaging.
""".trimIndent()

        addInfoCard(root, details)
    }

    private fun showAreaWeather(
        root: LinearLayout,
        samples: List<Map<String, JSONObject>>
    ) {
        val times = samples.firstOrNull()
            ?.get("GFS_WEATHER")
            ?.optJSONObject("hourly")
            ?.optJSONArray("time")

        val count = times?.length() ?: 0

        for (model in listOf("GFS", "ECMWF")) {
            val key = "${model}_WEATHER"

            val output = StringBuilder()
            output.append(
                "TIME              WIND AVG/RANGE(kn)  WIND DIR   GUST AVG/RANGE\n"
            )
            output.append(
                "--------------------------------------------------------------------------\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"
                val wind = getValues(samples, key, "wind_speed_10m", i)
                val direction = getValues(samples, key, "wind_direction_10m", i)
                val gust = getValues(samples, key, "wind_gusts_10m", i)

                output.append(
                    String.format(
                        Locale.US,
                        "%-18s %-19s %-10s %s\n",
                        time.replace("T", " "),
                        rangeText(wind),
                        directionMean(direction),
                        rangeText(gust)
                    )
                )
            }

            addForecastTable(root, "$model AREA WIND FORECAST", output.toString())

            val rainOutput = StringBuilder()
            rainOutput.append(
                "TIME              RAIN(mm) AVG/RANGE  PROBABILITY AVG/RANGE(%)\n"
            )
            rainOutput.append(
                "-------------------------------------------------------------------\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"
                val rain = getValues(samples, key, "rain", i)
                val probability =
                    getValues(samples, key, "precipitation_probability", i)

                rainOutput.append(
                    String.format(
                        Locale.US,
                        "%-18s %-20s %s\n",
                        time.replace("T", " "),
                        rangeText(rain),
                        rangeText(probability)
                    )
                )
            }

            addForecastTable(root, "$model AREA RAINFALL", rainOutput.toString())

            val cloudOutput = StringBuilder()
            cloudOutput.append(
                "TIME              TOTAL       LOW         MID         HIGH\n"
            )
            cloudOutput.append(
                "----------------------------------------------------------------\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"
                val total = getValues(samples, key, "cloud_cover", i)
                val low = getValues(samples, key, "cloud_cover_low", i)
                val mid = getValues(samples, key, "cloud_cover_mid", i)
                val high = getValues(samples, key, "cloud_cover_high", i)

                cloudOutput.append(
                    String.format(
                        Locale.US,
                        "%-18s %-11s %-11s %-11s %s\n",
                        time.replace("T", " "),
                        rangeText(total),
                        rangeText(low),
                        rangeText(mid),
                        rangeText(high)
                    )
                )
            }

            addForecastTable(
                root,
                "$model AREA CLOUD COVER (%)",
                cloudOutput.toString()
            )

            val visibilityOutput = StringBuilder()
            visibilityOutput.append(
                "TIME              VISIBILITY AVG/RANGE (km)\n"
            )
            visibilityOutput.append(
                "------------------------------------------------\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"
                val visibility = getValues(samples, key, "visibility", i)

                visibilityOutput.append(
                    String.format(
                        Locale.US,
                        "%-18s %s\n",
                        time.replace("T", " "),
                        visibilityText(visibility)
                    )
                )
            }

            addForecastTable(
                root,
                "$model AREA VISIBILITY",
                visibilityOutput.toString()
            )
        }
    }

    private fun showAreaMarine(
        root: LinearLayout,
        samples: List<Map<String, JSONObject>>
    ) {
        val times = samples.firstOrNull()
            ?.get("GFS_WAVES")
            ?.optJSONObject("hourly")
            ?.optJSONArray("time")

        val count = times?.length() ?: 0

        val waveTypes = listOf(
            WaveType(
                "SIGNIFICANT WAVE",
                "wave_height",
                "wave_direction",
                "wave_period"
            ),
            WaveType(
                "WIND WAVE",
                "wind_wave_height",
                "wind_wave_direction",
                "wind_wave_period"
            ),
            WaveType(
                "PRIMARY SWELL",
                "swell_wave_height",
                "swell_wave_direction",
                "swell_wave_period"
            ),
            WaveType(
                "SECONDARY SWELL",
                "secondary_swell_wave_height",
                "secondary_swell_wave_direction",
                "secondary_swell_wave_period"
            )
        )

        for (model in listOf("GFS", "ECMWF")) {
            val key = "${model}_WAVES"

            for (wave in waveTypes) {
                val output = StringBuilder()

                output.append(
                    "TIME              HEIGHT AVG/RANGE(m)  DIRECTION   PERIOD AVG/RANGE(s)\n"
                )
                output.append(
                    "-------------------------------------------------------------------------------\n"
                )

                for (i in 0 until count) {
                    val time = times?.optString(i, "--") ?: "--"

                    val height = getValues(samples, key, wave.height, i)
                    val direction = getValues(samples, key, wave.direction, i)
                    val period = getValues(samples, key, wave.period, i)

                    output.append(
                        String.format(
                            Locale.US,
                            "%-18s %-20s %-11s %s\n",
                            time.replace("T", " "),
                            rangeText(height),
                            directionMean(direction),
                            rangeText(period)
                        )
                    )
                }

                
                addForecastTable(
                    root,
                    "$model AREA ${wave.title}",
                    output.toString()
                )
            }

            // HOURLY DOUGLAS SEA STATE
            val seaStateOutput = StringBuilder()

            seaStateOutput.append(
                "TIME              WAVE HEIGHT AVG/RANGE(m)  SEA STATE\n"
            )
            seaStateOutput.append(
                "---------------------------------------------------------------\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"

                val heights = getValues(
                    samples,
                    key,
                    "wave_height",
                    i
                )

                val meanHeight = average(heights)

                seaStateOutput.append(
                    String.format(
                        Locale.US,
                        "%-18s %-27s %s\n",
                        time.replace("T", " "),
                        rangeText(heights),
                        seaState(meanHeight)
                    )
                )
            }

            addForecastTable(
                root,
                "$model AREA DOUGLAS SEA STATE",
                seaStateOutput.toString()
            )
        }
    }

    private fun seaState(height: Double?): String {
        if (height == null) return "N/A"

        return when {
            height < 0.1 -> "0 Calm"
            height < 0.5 -> "1 Calm"
            height < 1.25 -> "2 Smooth"
            height < 2.5 -> "3 Slight"
            height < 4.0 -> "4 Moderate"
            height < 6.0 -> "5 Rough"
            height < 9.0 -> "6 Very Rough"
            height < 14.0 -> "7 High"
            height < 20.0 -> "8 Very High"
            else -> "9 Phenomenal"
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        val textView = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

        parent.addView(textView)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        val space = View(this)
        parent.addView(
            space,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height
            )
        )
    }

    private fun addInfoCard(
        parent: LinearLayout,
        message: String
    ) {
        val card = TextView(this).apply {
            text = message
            textSize = 13f
            setTextColor(white)
            setPadding(16, 16, 16, 16)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 14f
                setStroke(1, cyan)
            }
        }

        parent.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun addForecastTable(
        parent: LinearLayout,
        heading: String,
        tableData: String
    ) {
        addSpace(parent, 22)
        addText(parent, heading, 17f, cyan, true)
        addSpace(parent, 8)

        val horizontalScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = true
        }

        val tableText = TextView(this).apply {
            text = tableData
            textSize = 11f
            setTextColor(white)
            typeface = Typeface.MONOSPACE
            setPadding(14, 14, 14, 14)
            setTextIsSelectable(true)
            background = GradientDrawable().apply {
                setColor(Color.rgb(4, 35, 53))
                cornerRadius = 12f
                setStroke(1, Color.rgb(0, 125, 150))
            }
        }

        horizontalScroll.addView(tableText)

        parent.addView(
            horizontalScroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }
}
