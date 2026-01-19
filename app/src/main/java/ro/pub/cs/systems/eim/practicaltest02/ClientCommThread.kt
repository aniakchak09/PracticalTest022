package ro.pub.cs.systems.eim.practicaltest02

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class ClientCommThread(
    private val clientSocket: Socket,
    private val cacheData: MutableMap<String, WeatherData>
) : Thread() {
    override fun run() {
        try {
            val reader = BufferedReader(InputStreamReader(clientSocket.getInputStream()))
            val writer = PrintWriter(clientSocket.getOutputStream(), true)

            val city = reader.readLine()
            val infoType = reader.readLine()

            if (city == null || infoType == null) {
                writer.println("Invalid input")
                clientSocket.close()
                return
            }

            var weatherData: WeatherData? = null
            synchronized(cacheData) {
                if (cacheData.containsKey(city)) {
                    weatherData = cacheData[city]
                    Log.d("ClientCommThread", "Data for $city found in cache.")
                }
            }

            if (weatherData == null) {
                Log.d("ClientCommThread", "Data for $city not found in cache. Fetching from API.")
                weatherData = fetchWeatherData(city)
                if (weatherData != null) {
                    synchronized(cacheData) {
                        cacheData[city] = weatherData
                    }
                } else {
                    writer.println("Error fetching data from API")
                    clientSocket.close()
                    return
                }
            }

            val response = when (infoType.lowercase()) {
                "temperature" -> "Temperature: ${weatherData.temperature} °C"
                "windspeed" -> "Wind Speed: ${weatherData.windSpeed} m/s"
                "condition" -> "Condition: ${weatherData.condition}"
                "pressure" -> "Pressure: ${weatherData.pressure} hPa"
                "humidity" -> "Humidity: ${weatherData.humidity} %"
                "all" -> "Temperature: ${weatherData.temperature} °C\n" +
                        "Wind Speed: ${weatherData.windSpeed} m/s\n" +
                        "Condition: ${weatherData.condition}\n" +
                        "Pressure: ${weatherData.pressure} hPa\n" +
                        "Humidity: ${weatherData.humidity} %"
                else -> "Invalid info type requested"
            }

            writer.println(response)
        } catch (e: Exception) {
            Log.e("ClientCommThread", "Error in communication", e)
        } finally {
            try {
                clientSocket.close()
            } catch (e: Exception) {
                Log.e("ClientCommThread", "Error closing socket", e)
            }
        }
    }

    private fun fetchWeatherData(city: String): WeatherData? {
        val apiKey = "e03c3b32cfb5a6f7069f2ef29237d87e"
        val urlString =
            "https://api.openweathermap.org/data/2.5/weather?q=$city&units=metric&appid=$apiKey"

        return try {
            val url = java.net.URL(urlString)
            val response = url.readText()
            val json = org.json.JSONObject(response)

            val main = json.getJSONObject("main")
            val wind = json.getJSONObject("wind")
            val weather = json.getJSONArray("weather").getJSONObject(0)

            WeatherData(
                temperature = main.getString("temp"),
                windSpeed = wind.getString("speed"),
                condition = weather.getString("main"),
                pressure = main.getString("pressure"),
                humidity = main.getString("humidity")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}