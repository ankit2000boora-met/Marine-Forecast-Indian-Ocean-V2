
package com.marine.forecast.indianocean

import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class MarineDataRepository {

    fun fetchAll(
        latitude: Double,
        longitude: Double
    ): Map<String, JSONObject> {

        require(latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90."
        }

        require(longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180."
        }

        val lat = String.format(Locale.US, "%.4f", latitude)
        val lon = String.format(Locale.US, "%.4f", longitude)

        val data = linkedMapOf<String, JSONObject>()

        // GFS weather
        data["GFS_WEATHER"] = fetchJson(
            weatherUrl(lat, lon, "ncep_gfs_global")
        )

        // ECMWF weather
        data["ECMWF_WEATHER"] = fetchJson(
            weatherUrl(lat, lon, "ecmwf_ifs")
        )

        // GFS wave model
        data["GFS_WAVES"] = fetchJson(
            marineUrl(lat, lon, "ncep_gfswave025")
        )

        // ECMWF wave model
        data["ECMWF_WAVES"] = fetchJson(
            marineUrl(lat, lon, "ecmwf_wam")
        )

        // Latest reported model run metadata
        data["GFS_MODEL_INFO"] = fetchModelMetadata(
            "ncep_gfs_global"
        )

        data["ECMWF_MODEL_INFO"] = fetchModelMetadata(
            "ecmwf_ifs"
        )

        return data
    }

    private fun weatherUrl(
        lat: String,
        lon: String,
        model: String
    ): String {

        val variables = listOf(
            "wind_speed_10m",
            "wind_direction_10m",
            "wind_gusts_10m",
            "cloud_cover",
            "cloud_cover_low",
            "cloud_cover_mid",
            "cloud_cover_high",
            "precipitation",
            "rain",
            "precipitation_probability",
            "visibility",
            "weather_code"
        ).joinToString(",")

        return "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat" +
            "&longitude=$lon" +
            "&hourly=$variables" +
            "&models=$model" +
            "&wind_speed_unit=kn" +
            "&precipitation_unit=mm" +
            "&forecast_hours=120" +
            "&timezone=Asia%2FKolkata" +
            "&cell_selection=sea"
    }

    private fun marineUrl(
        lat: String,
        lon: String,
        model: String
    ): String {

        val variables = listOf(
            "wave_height",
            "wave_direction",
            "wave_period",
            "wind_wave_height",
            "wind_wave_direction",
            "wind_wave_period",
            "swell_wave_height",
            "swell_wave_direction",
            "swell_wave_period",
            "secondary_swell_wave_height",
            "secondary_swell_wave_direction",
            "secondary_swell_wave_period"
        ).joinToString(",")

        return "https://marine-api.open-meteo.com/v1/marine" +
            "?latitude=$lat" +
            "&longitude=$lon" +
            "&hourly=$variables" +
            "&models=$model" +
            "&forecast_hours=120" +
            "&timezone=Asia%2FKolkata" +
            "&cell_selection=sea"
    }

    // Retrieves latest reported initialization metadata
    private fun fetchModelMetadata(
        model: String
    ): JSONObject {

        return try {

            val address =
                "https://api.open-meteo.com/data/$model/static/meta.json"

            fetchJson(address)

        } catch (e: Exception) {

            JSONObject().apply {
                put("metadata_error", true)
                put(
                    "reason",
                    e.message ?: "Model metadata unavailable"
                )
            }
        }
    }

    private fun fetchJson(address: String): JSONObject {

        val connection = URL(address)
            .openConnection() as HttpURLConnection

        try {

            connection.requestMethod = "GET"
            connection.connectTimeout = 20000
            connection.readTimeout = 30000

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            } ?: throw IOException(
                "Server returned HTTP $status"
            )

            val response = BufferedReader(
                InputStreamReader(stream, Charsets.UTF_8)
            ).use { reader ->
                reader.readText()
            }

            if (status !in 200..299) {
                throw IOException(
                    "API error HTTP $status: $response"
                )
            }

            val json = JSONObject(response)

            if (json.optBoolean("error", false)) {
                throw IOException(
                    json.optString(
                        "reason",
                        "Forecast data unavailable"
                    )
                )
            }

            return json

        } finally {
            connection.disconnect()
        }
    }
}
