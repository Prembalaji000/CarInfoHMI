package com.example.carinfo.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.carinfo.MyUiState
import com.example.carinfo.domin.CarConnectionState

@Composable
fun VehicleInfoScreen(
    state: MyUiState,
    onReconnect: () -> Unit,
    onDisconnect: () -> Unit
) {

    val statusText = when (
        val connection = state.connectionState
    ) {
        CarConnectionState.Connected -> "Connected"
        CarConnectionState.Connecting -> "Connecting"
        CarConnectionState.Disconnected -> "Disconnected"
        CarConnectionState.ServiceUnavailable -> "Service unavailable"
        CarConnectionState.UnsupportedDevice -> "Not an automotive device"
        is CarConnectionState.Error -> connection.message
    }

    val isConnected = state.connectionState == CarConnectionState.Connected

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SMART DRIVE",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Vehicle information",
            style = MaterialTheme.typography.titleLarge
        )
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text("CarService status")
                Text(
                    text = statusText,
                    color = if (isConnected) {
                        Color(0xFF36B37E)
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        if (state.isLoading == true) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        VehicleInfoCard(
            title = "Manufacturer",
            value = state.vehicleInfo
                ?.manufacturer
                ?: "Unavailable"
        )

        VehicleInfoCard(
            title = "Model",
            value = state.vehicleInfo
                ?.model
                ?: "Unavailable"
        )

        VehicleInfoCard(
            title = "Model year",
            value = state.vehicleInfo
                ?.modelYear
                ?.toString()
                ?: "Unavailable"
        )

        state.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                enabled = state.connectionState != CarConnectionState.Connecting,
                onClick = onReconnect
            ) {
                Text("Reconnect")
            }

            OutlinedButton(
                modifier = Modifier.weight(1f),
                enabled = isConnected,
                onClick = onDisconnect
            ) {
                Text("Disconnect")
            }
        }
    }
}

@Composable
private fun VehicleInfoCard(
    title: String,
    value: String
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}