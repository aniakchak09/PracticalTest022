package ro.pub.cs.systems.eim.practicaltest02

import android.util.Log
import java.util.logging.Handler

class ClientThread(
    private val address: String,
    private val port: Int,
    private val city: String,
    private val infoType: String,
    private val onResult: (String, ERROR) -> Unit
): Thread() {
    override fun run() {
        if (address.isEmpty() || port <= 0) {
            return
        }

        try {
            val socket = java.net.Socket(address, port)
            val writer = java.io.PrintWriter(socket.getOutputStream(), true)
            val reader = java.io.BufferedReader(java.io.InputStreamReader(socket.getInputStream()))

            // Trimite cererea către server
            writer.println(city)
            writer.println(infoType)

            // Primește răspunsul de la server
            val response = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                response.append(line).append("\n")
            }

            // Afișează răspunsul în log pentru debug
            Log.d("ClientThread", "Response from server:\n$response")

            // Închide conexiunea
            reader.close()
            writer.close()
            socket.close()

            postResult(response.toString().trim(), ERROR.NONE)
        } catch (e: Exception) {
            e.printStackTrace()
            postResult("", ERROR.CONNECTION_FAILED)
        }
    }

    private fun postResult(result: String, error: ERROR) {
        onResult(result, error)
    }
}