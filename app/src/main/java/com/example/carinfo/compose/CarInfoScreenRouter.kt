package com.example.carinfo.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carinfo.CarInfoViewModel

@Composable
fun CarInfoScreenRouter(
    viewModel: CarInfoViewModel
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VehicleInfoScreen(
        state = uiState,
        onReconnect = { viewModel.reconnect() },
        onDisconnect = { viewModel.disconnect() }
    )
}