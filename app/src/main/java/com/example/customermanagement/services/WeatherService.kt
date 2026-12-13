package com.example.customermanagement.services

import com.example.customermanagement.models.Weather
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherService {

    private val apiUrl =
        "https://api.open-meteo.com/v1/forecast" +
                "?latitude=53.3498" +
                "&longitude=-6.2603" +
                "&current=temperature_2m"

    fun getCurrentWeather(
        onSuccess: (Weather) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            var connection: HttpURLConnection? = null

            try {
                val url = URL(apiUrl)

                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == 200) {

                    val response = connection.inputStream
                        .bufferedReader().use { it.readText() }

                    val json = JSONObject(response)
                    val current = json.getJSONObject("current")

                    val weather = Weather(
                        temperature = current.getDouble("temperature_2m"),
                        time = current.getString("time"),
                        unit = "°C"
                    )

                    onSuccess(weather)

                } else {
                    onError("Unable to retrieve weather data.")
                }

            } catch (e: Exception) {
                onError(e.message ?: "Connection error.")

            } finally {
                connection?.disconnect()
            }
        }.start()
    }
}