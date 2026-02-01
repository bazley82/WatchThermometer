package com.example.watchthermometer

import android.content.Context
import android.util.Log
import com.samsung.android.service.health.tracking.ConnectionListener
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.HealthTrackingService
import com.samsung.android.service.health.tracking.HealthTrackerException
import com.samsung.android.service.health.tracking.data.DataPoint
import com.samsung.android.service.health.tracking.data.HealthTrackerType
import com.samsung.android.service.health.tracking.data.ValueKey

data class TemperatureData(
    val objectTemp: Float,
    val ambientTemp: Float
)

class TemperatureSensorManager(
    private val context: Context,
    private val onConnectionStatus: (String) -> Unit
) {

    private var healthTrackingService: HealthTrackingService? = null
    private var healthTracker: HealthTracker? = null
    private var listener: ((TemperatureData) -> Unit)? = null
    private var isConnecting = false
    private var isConnected = false

    private val connectionListener = object : ConnectionListener {
        override fun onConnectionSuccess() {
            Log.d("TempManager", "Health Tracking Service connected successfully")
            isConnected = true
            isConnecting = false
            onConnectionStatus("Service Connected")
            
            try {
                onConnectionStatus("Initializing Sensor...")
                // Try On-Demand first
                healthTracker = healthTrackingService?.getHealthTracker(HealthTrackerType.SKIN_TEMPERATURE_ON_DEMAND)
                
                if (healthTracker == null) {
                    Log.w("TempManager", "On-Demand not found, trying Continuous")
                    healthTracker = healthTrackingService?.getHealthTracker(HealthTrackerType.SKIN_TEMPERATURE)
                }

                if (healthTracker != null) {
                    Log.d("TempManager", "Sensor tracker obtained")
                    onConnectionStatus("Ready")
                } else {
                    Log.e("TempManager", "No temperature sensor found")
                    onConnectionStatus("Sensor Not Found")
                }
            } catch (e: SecurityException) {
                Log.e("TempManager", "Security Error: Check permissions/Developer Mode", e)
                onConnectionStatus("Privileged Access Denied")
            } catch (e: Exception) {
                Log.e("TempManager", "Error obtaining tracker: ${e.message}", e)
                onConnectionStatus("Sensor Error")
            }
        }

        override fun onConnectionEnded() {
            Log.d("TempManager", "Connection ended")
            isConnected = false
            isConnecting = false
            onConnectionStatus("Disconnected")
        }

        override fun onConnectionFailed(error: HealthTrackerException) {
            Log.e("TempManager", "Connection failed: ${error.message}", error)
            isConnected = false
            isConnecting = false
            onConnectionStatus("Connection Failed")
        }
    }

    fun connect() {
        if (isConnected) {
            Log.d("TempManager", "Already connected")
            return
        }
        if (isConnecting) {
            Log.d("TempManager", "Connection already in progress")
            return
        }

        Log.d("TempManager", "Starting service connection...")
        onConnectionStatus("Connecting...")
        isConnecting = true
        
        try {
            healthTrackingService = HealthTrackingService(connectionListener, context)
            healthTrackingService?.connectService()
        } catch (e: Exception) {
            Log.e("TempManager", "Failed to initiate connection", e)
            isConnecting = false
            onConnectionStatus("Init Error")
        }
    }

    fun disconnect() {
        try {
            healthTrackingService?.disconnectService()
            isConnected = false
            isConnecting = false
        } catch (e: Exception) {
            Log.e("TempManager", "Error disconnecting", e)
        }
    }

    fun startMeasuring(onTemperatureUpdate: (TemperatureData) -> Unit) {
        listener = onTemperatureUpdate
        if (healthTracker == null) {
            Log.e("TempManager", "Cannot start measure: Tracker is null")
            onConnectionStatus("Sensor Missing")
            return
        }
        try {
            Log.d("TempManager", "Setting event listener...")
            healthTracker?.setEventListener(trackerEventListener)
        } catch (e: Exception) {
            Log.e("TempManager", "Error starting measurement", e)
            onConnectionStatus("Start Failed")
        }
    }

    private val trackerEventListener = object : HealthTracker.TrackerEventListener {
        override fun onDataReceived(dataPointList: List<DataPoint>) {
            Log.d("TempManager", "Data points received: ${dataPointList.size}")
            for (dataPoint in dataPointList) {
                val objectTemp = dataPoint.getValue(ValueKey.SkinTemperatureSet.OBJECT_TEMPERATURE)
                val ambientTemp = dataPoint.getValue(ValueKey.SkinTemperatureSet.AMBIENT_TEMPERATURE)
                
                if (objectTemp != null && ambientTemp != null) {
                    listener?.invoke(TemperatureData(objectTemp, ambientTemp))
                }
            }
        }

        override fun onFlushCompleted() {
            Log.d("TempManager", "Flush done")
        }

        override fun onError(error: HealthTracker.TrackerError) {
            Log.e("TempManager", "Tracker error occurred: $error")
            if (error == HealthTracker.TrackerError.PERMISSION_ERROR) {
                onConnectionStatus("Permission Error")
            } else {
                onConnectionStatus("Sensor Error: $error")
            }
        }
    }

    fun stopMeasuring() {
        try {
            Log.d("TempManager", "Stopping measurement...")
            healthTracker?.flush()
            healthTracker?.setEventListener(null)
        } catch (e: Exception) {
            Log.e("TempManager", "Error stopping measurement", e)
        }
    }
}
