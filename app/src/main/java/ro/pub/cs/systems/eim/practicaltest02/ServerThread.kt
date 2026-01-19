package ro.pub.cs.systems.eim.practicaltest02

import org.json.JSONObject
import java.net.ServerSocket
import java.net.URL
import java.util.Collections

class ServerThread(
    private val port: Int
) : Thread() {
    private var serverSocket: ServerSocket? = null
    private val cacheData = Collections.synchronizedMap(mutableMapOf<String, WeatherData>())

    override fun run() {
        try {
            serverSocket = ServerSocket(port)
            while (!Thread.currentThread().isInterrupted) {
                val clientSocket = serverSocket!!.accept()
                val clientCommThread = ClientCommThread(clientSocket, cacheData)
                clientCommThread.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            serverSocket?.close()
        }
    }

    fun stopServer() {
        interrupt()
        serverSocket?.close()
    }

    fun fetchWeatherData(city: String): WeatherData? {
        val apiKey = "e03c3b32cfb5a6f7069f2ef29237d87e" //
        val urlString = "https://api.openweathermap.org/data/2.5/weather?q=$city&units=metric&appid=$apiKey"

        return try {
            val url = URL(urlString)
            val response = url.readText() // Folosește extensia Kotlin pentru citire simplă
            val json = JSONObject(response)

            // Extragerea datelor conform cerinței [cite: 44]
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