package com.example.watchthermometer

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.lazy.AutoCenteringParams

class MainActivity : ComponentActivity() {

    private lateinit var sensorManager: TemperatureSensorManager
    private var connectionStatus by mutableStateOf("Initializing...")

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            sensorManager.connect()
        } else {
            connectionStatus = "Permission Denied"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sensorManager = TemperatureSensorManager(this) { status ->
            connectionStatus = status
        }

        setContent {
            ThermometerApp(sensorManager, connectionStatus)
        }

        // Delay connection until we check permissions to avoid redundant calls
        permissionLauncher.launch(Manifest.permission.BODY_SENSORS)
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.disconnect()
    }
}

@Composable
fun ThermometerApp(sensorManager: TemperatureSensorManager, status: String) {
    var tempData by remember { mutableStateOf<TemperatureData?>(null) }
    var isMeasuring by remember { mutableStateOf(false) }
    val listState = rememberScalingLazyListState()

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) }
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 24.dp,
                start = 10.dp,
                end = 10.dp,
                bottom = 40.dp
            ),
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "THERMOMETER",
                        style = MaterialTheme.typography.caption2,
                        color = Color.Gray,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = status.uppercase(),
                        style = MaterialTheme.typography.caption3,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            status.contains("Ready", ignoreCase = true) -> Color(0xFF00FFCC)
                            status.contains("Connecting", ignoreCase = true) || 
                            status.contains("Connected", ignoreCase = true) ||
                            status.contains("Initializing", ignoreCase = true) -> Color.Yellow
                            else -> Color.Red
                        }
                    )
                }
            }

            // Temperature Display
            item {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF1A1A1A),
                                    Color(0xFF0A0A0A)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SURFACE",
                            style = MaterialTheme.typography.caption3,
                            color = Color(0xFF00BFFF),
                            fontSize = 10.sp
                        )
                        Text(
                            text = tempData?.let { String.format("%.1f°", it.objectTemp) } ?: "--.-°",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "AMBIENT: " + (tempData?.let { String.format("%.1f°", it.ambientTemp) } ?: "--.-°"),
                            style = MaterialTheme.typography.caption3,
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Controls
            item {
                if (status.contains("Ready", ignoreCase = true)) {
                    Button(
                        onClick = {
                            if (isMeasuring) {
                                sensorManager.stopMeasuring()
                            } else {
                                sensorManager.startMeasuring { newData ->
                                    tempData = newData
                                }
                            }
                            isMeasuring = !isMeasuring
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (isMeasuring) Color(0xFFFF4444) else Color(0xFF00BFFF)
                        )
                    ) {
                        Text(
                            text = if (isMeasuring) "STOP" else "START MEASURE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    // Reconnect Button for error states
                    CompactButton(
                        onClick = { sensorManager.connect() },
                        modifier = Modifier.padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("RETRY", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
