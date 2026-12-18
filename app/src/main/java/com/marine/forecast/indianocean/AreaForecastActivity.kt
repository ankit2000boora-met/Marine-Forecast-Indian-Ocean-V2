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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.abs

class AreaForecastActivity : AppCompatActivity() {

    private val navy = Color.rgb(4, 23, 42)
    private val cyan = Color.rgb(0, 210, 225)
    private val white = Color.WHITE

    private val coordinateFields =
        mutableListOf<Pair<EditText, EditText>>()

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

    private fun addCoordinateCard(
        parent: LinearLayout,
        heading: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 17, 12, 17)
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
                marginEnd = 4
            }
        )

        fields.addView(
            longitude,
            LinearLayout.LayoutParams(0, 55, 1f).apply {
                marginStart = 4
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

        // Generate 20 locations in a 4-row x 5-column grid.
        val samplePoints = mutableListOf<Pair<Double, Double>>()

        for (row in 0 until 4) {
            val vertical = row / 3.0

            for (col in 0 until 5) {
                val horizontal = col / 4.0

                val northLat =
                    nw.first + (ne.first - nw.first) * horizontal
                val southLat =
                    sw.first + (se.first - sw.first) * horizontal

                val northLon =
                    nw.second + (ne.second - nw.second) * horizontal
                val southLon =
                    sw.second + (se.second - sw.second) * horizontal

                val latitude =
                    northLat + (southLat - northLat) * vertical
                val longitude =
                    northLon + (southLon - northLon) * vertical

                samplePoints.add(Pair(latitude, longitude))
            }
        }

        val centre = Pair(
            (nw.first + ne.first + se.first + sw.first) / 4.0,
            (nw.second + ne.second + se.second + sw.second) / 4.0
        )

        forecastContainer.removeAllViews()
        generateButton.isEnabled = false
        generateButton.alpha = 0.5f

        statusView.text =
            "Downloading live forecasts from 20 area locations...\nPlease wait."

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
                        "20 sampling locations • Centre: " +
                        String.format(
                            Locale.US,
                            "%.3f°, %.3f°",
                            centre.first,
                            centre.second
                        )

                    showAreaSummary(forecastContainer)
                    showAreaWeather(forecastContainer, results)
                    showAreaMarine(forecastContainer, results)
                    showAreaModelRunInfo(forecastContainer, results)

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
            x += cos(radians)
            y += sin(radians)
        }

        if (abs(x) < 0.000001 && abs(y) < 0.000001) {
            return "Variable"
        }

        val degrees =
            (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0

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

    private fun showAreaSummary(root: LinearLayout) {
        addSpace(root, 22)
        addText(root, "AREA SAMPLING INFORMATION", 19f, cyan, true)
        addSpace(root, 10)

        val details = """
Sampling method: 20 locations (4 rows x 5 columns)
1. North-West to North-East boundary
2. Second row across the area
3. Third row across the area
4. South-West to South-East boundary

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

            addForecastTable(
                root,
                "$model AREA WIND FORECAST",
                output.toString()
            )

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

            addForecastTable(
                root,
                "$model AREA RAINFALL",
                rainOutput.toString()
            )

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
        output.append("TIME\tWIND AVG/RANGE (kn)\tWIND DIR\tGUST AVG/RANGE\n")

        for (i in 0 until count) {
            val time = times?.optString(i, "--") ?: "--"
            val wind = getValues(samples, key, "wind_speed_10m", i)
            val direction = getValues(samples, key, "wind_direction_10m", i)
            val gust = getValues(samples, key, "wind_gusts_10m", i)

            output.append(
                "${time.replace("T", " ")}\t" +
                "${rangeText(wind)}\t" +
                "${directionMean(direction)}\t" +
                "${rangeText(gust)}\n"
            )
        }

        addForecastTable(root, "$model AREA WIND FORECAST", output.toString())

        val rainOutput = StringBuilder()
        rainOutput.append("TIME\tRAIN (mm) AVG/RANGE\tPROBABILITY AVG/RANGE (%)\n")

        for (i in 0 until count) {
            val time = times?.optString(i, "--") ?: "--"
            val rain = getValues(samples, key, "rain", i)
            val probability = getValues(
                samples, key, "precipitation_probability", i
            )

            rainOutput.append(
                "${time.replace("T", " ")}\t" +
                "${rangeText(rain)}\t" +
                "${rangeText(probability)}\n"
            )
        }

        addForecastTable(root, "$model AREA RAINFALL", rainOutput.toString())

        val cloudOutput = StringBuilder()
        cloudOutput.append("TIME\tTOTAL\tLOW\tMID\tHIGH\n")

        for (i in 0 until count) {
            val time = times?.optString(i, "--") ?: "--"
            val total = getValues(samples, key, "cloud_cover", i)
            val low = getValues(samples, key, "cloud_cover_low", i)
            val mid = getValues(samples, key, "cloud_cover_mid", i)
            val high = getValues(samples, key, "cloud_cover_high", i)

            cloudOutput.append(
                "${time.replace("T", " ")}\t" +
                "${rangeText(total)}\t" +
                "${rangeText(low)}\t" +
                "${rangeText(mid)}\t" +
                "${rangeText(high)}\n"
            )
        }

        addForecastTable(root, "$model AREA CLOUD COVER (%)", cloudOutput.toString())

        val visibilityOutput = StringBuilder()
        visibilityOutput.append("TIME\tVISIBILITY AVG/RANGE (km)\n")

        for (i in 0 until count) {
            val time = times?.optString(i, "--") ?: "--"
            val visibility = getValues(samples, key, "visibility", i)

            visibilityOutput.append(
                "${time.replace("T", " ")}\t" +
                "${visibilityText(visibility)}\n"
            )
        }

        addForecastTable(root, "$model AREA VISIBILITY", visibilityOutput.toString())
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
                "TIME\tHEIGHT AVG/RANGE(m)\tDIRECTION\tPERIOD AVG/RANGE(s)\n"
            )

            for (i in 0 until count) {
                val time = times?.optString(i, "--") ?: "--"

                val height = getValues(samples, key, wave.height, i)
                val direction = getValues(samples, key, wave.direction, i)
                val period = getValues(samples, key, wave.period, i)

                output.append(
                    "${time.replace("T", " ")}\t" +
                    "${rangeText(height)}\t" +
                    "${directionMean(direction)}\t" +
                    "${rangeText(period)}\n"
                )
            }

            addForecastTable(
                root,
                "$model AREA ${wave.title}",
                output.toString()
            )
        }
    }

    addSpace(root, 8)
    addText(
        root,
        "Wave height: metres | Direction: degrees | Period: seconds",
        11f, Color.LTGRAY, false
    )
}

    // Displays model run information once for the complete area.
    private fun showAreaModelRunInfo(
        root: LinearLayout,
        results: List<Map<String, JSONObject>>
    ) {
        fun formatRun(info: JSONObject?): String {
            if (info == null ||
                info.optBoolean("metadata_error", false)
            ) {
                return "Metadata unavailable"
            }

            val timestamp = info.optLong(
                "last_run_initialisation_time",
                0L
            )

            if (timestamp <= 0L) {
                return "Not reported"
            }

            return try {
                val formatter = java.text.SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale.US
                )
                formatter.timeZone =
                    java.util.TimeZone.getTimeZone("UTC")

                formatter.format(
                    java.util.Date(timestamp * 1000L)
                ) + " UTC"

            } catch (e: Exception) {
                "Time unavailable"
            }
        }

        val modelInfo = results.firstOrNull()

        addSpace(root, 22)
        addText(
            root,
            "MODEL RUN INITIALIZATION",
            19f,
            cyan,
            true
        )
        addSpace(root, 10)

        addInfoCard(
            root,
            "GFS latest reported run: " +
                formatRun(modelInfo?.get("GFS_MODEL_INFO")) +
                "\n\nECMWF latest reported run: " +
                formatRun(modelInfo?.get("ECMWF_MODEL_INFO"))
        )
    }

    // Draws a bordered table with individual row and column cells.
    
 fun addForecastTable(
    parent: LinearLayout,
    heading: String,
    content: String
) {
    addSpace(parent, 24)
    addText(parent, heading, 18f, cyan, true)
    addSpace(parent, 10)

    val lines = content.lines()
        .filter { it.isNotBlank() }
        .filterNot { line ->
            line.trim().all { it == '-' }
        }

    val tableCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(3, 3, 3, 3)
        background = GradientDrawable().apply {
            setColor(Color.rgb(4, 35, 53))
            cornerRadius = 10f
            setStroke(3, cyan)
        }
    }

    val horizontalScroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = true
        isFillViewport = false
    }

    val table = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    val density = resources.displayMetrics.density

    for ((rowIndex, line) in lines.withIndex()) {

        val cells = line.trim().split("\t")

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        for ((cellIndex, cell) in cells.withIndex()) {

            // Fixed width for each column
            val columnWidthDp = if (cellIndex == 0) {
                165
            } else {
                215
            }

            val cellView = TextView(this).apply {
                text = cell.trim()
                textSize = 11f
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(if (rowIndex == 0) cyan else white)
                setPadding(8, 12, 8, 12)

                isSingleLine = true
                maxLines = 1

                setLineSpacing(2f, 1f)

                background = GradientDrawable().apply {
                    setColor(
                        if (rowIndex == 0) {
                            Color.rgb(9, 67, 87)
                        } else {
                            Color.rgb(4, 35, 53)
                        }
                    )
                    setStroke(1, cyan)
                }

                if (rowIndex == 0) {
                    setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                }
            }

            row.addView(
                cellView,
                LinearLayout.LayoutParams(
                    (columnWidthDp * density).toInt(),
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            )
        }

        table.addView(
            row,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    horizontalScroll.addView(table)

    tableCard.addView(
        horizontalScroll,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

private fun addForecastTable(
    parent: LinearLayout,
    heading: String,
    content: String
) {
    addSpace(parent, 24)
    addText(parent, heading, 18f, cyan, true)
    addSpace(parent, 10)

    val lines = content.lines()
        .filter { it.isNotBlank() }
        .filterNot { line ->
            line.trim().all { it == '-' }
        }

    val tableCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(3, 3, 3, 3)
        background = GradientDrawable().apply {
            setColor(Color.rgb(4, 35, 53))
            cornerRadius = 10f
            setStroke(3, cyan)
        }
    }

    val horizontalScroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = true
        isFillViewport = false
    }

    val table = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    val density = resources.displayMetrics.density

    for ((rowIndex, line) in lines.withIndex()) {

        val cells = line.trim().split("\t")

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        for ((cellIndex, cell) in cells.withIndex()) {

            // Fixed width for each column
            val columnWidthDp = if (cellIndex == 0) {
                165
            } else {
                215
            }

            val cellView = TextView(this).apply {
                text = cell.trim()
                textSize = 11f
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(if (rowIndex == 0) cyan else white)
                setPadding(8, 12, 8, 12)

                isSingleLine = true
                maxLines = 1

                setLineSpacing(2f, 1f)

                background = GradientDrawable().apply {
                    setColor(
                        if (rowIndex == 0) {
                            Color.rgb(9, 67, 87)
                        } else {
                            Color.rgb(4, 35, 53)
                        }
                    )
                    setStroke(1, cyan)
                }

                if (rowIndex == 0) {
                    setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                }
            }

            row.addView(
                cellView,
                LinearLayout.LayoutParams(
                    (columnWidthDp * density).toInt(),
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            )
        }

        table.addView(
            row,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    horizontalScroll.addView(table)

    tableCard.addView(
        horizontalScroll,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    )

    parent.addView(
        tableCard,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    )
}

    private fun addInfoCard(
        parent: LinearLayout,
        information: String
    ) {
        val card = TextView(this).apply {
            text = information
            textSize = 13f
            setTextColor(white)
            setPadding(16, 16, 16, 16)
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 57, 79))
                cornerRadius = 14f
                setStroke(2, cyan)
            }
        }

        parent.addView(card)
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
