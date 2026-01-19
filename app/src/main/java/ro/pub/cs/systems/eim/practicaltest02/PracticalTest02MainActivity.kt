package ro.pub.cs.systems.eim.practicaltest02

import ads_mobile_sdk.h6
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.xr.glimmer.Button
import ro.pub.cs.systems.eim.practicaltest02.ui.theme.PracticalTest02Theme

enum class ERROR {
    NONE,
    INVALID_PARAMETERS,
    CONNECTION_FAILED,
    UNKNOWN
}

data class WeatherData(
    val temperature: String,
    val windSpeed: String,
    val condition: String,
    val pressure: String,
    val humidity: String
)

class MainActivity() : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticalTest02Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    content = { paddingValues ->
                        Column(
                            modifier = Modifier
                                .padding(paddingValues)
                                .fillMaxSize()
                        ) {
                            WeatherApp()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun WeatherApp() {
    var serverThread: ServerThread? = null
    var serverPort by remember { mutableStateOf("1234") }
    var clientAddress by remember { mutableStateOf("localhost") }
    var clientPort by remember { mutableStateOf("1234") }
    var city by remember { mutableStateOf("") }
    var infoType by remember { mutableStateOf("all") }
    var response by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Server Configuration")
        TextField(value = serverPort, onValueChange = { serverPort = it }, label = { Text("Server Port") })
        Button(
            onClick = {
                val port = serverPort.toIntOrNull()
                if (port != null) {
                    serverThread = ServerThread(port)
                    serverThread?.start()
                    Log.d("WeatherApp", "Server started on port $port")
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
            ) {
            Text("Start Server")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Text("Client Connection")
        TextField(value = clientAddress, onValueChange = { clientAddress = it }, label = { Text("Address") })
        TextField(value = clientPort, onValueChange = { clientPort = it }, label = { Text("Port") })
        TextField(value = city, onValueChange = { city = it }, label = { Text("City") })

        // Câmp pentru tipul de info: temperature, wind_speed, condition, pressure, humidity, all [cite: 44, 48]
        TextField(value = infoType, onValueChange = { infoType = it }, label = { Text("Information Type (all, temp, etc.)") })

        Button(
            onClick = {
                val address = clientAddress
                val port = clientPort.toIntOrNull()
                if (port != null) {
                    val clientThread = ClientThread(address, port, city, infoType) { result, error ->
                        response = when (error) {
                            ERROR.NONE -> "Request successful"
                            ERROR.INVALID_PARAMETERS -> "Invalid parameters"
                            ERROR.CONNECTION_FAILED -> "Connection failed"
                            ERROR.UNKNOWN -> "Unknown error"
                        }
                    }
                    clientThread.start()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("Send Request to Server")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Response:")
        Text(text = response, modifier = Modifier.fillMaxWidth().background(Color.LightGray).padding(8.dp))
    }
}
