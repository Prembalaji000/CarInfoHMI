package com.example.carinfo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.carinfo.data.VehicleInfoRepository
import com.example.carinfo.domin.CarConnectionState
import com.example.carinfo.domin.VehicleInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CarInfoViewModel(
    application: Application,
    private val connection: CarServiceConnection,
    private val repository: VehicleInfoRepository
): AndroidViewModel(application) {

    private val viewModelState = MutableStateFlow(
        MyViewModelState(
            isLoading = false
        )
    )

    val uiState = viewModelState
        .map { it.uiState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, viewModelState.value.uiState())

    init {
        observeConnection()
        observeVehicleInfo()
        connection.connect()
    }

    private fun observeConnection() {
        viewModelScope.launch {
            connection.connectionState.collect { state ->
                viewModelState.update {
                    it.copy(
                        connectionState = state
                    )
                }
            }
        }
    }

    private fun observeVehicleInfo() {
        viewModelScope.launch {
            connection.propertyManager.collectLatest { manager ->
                if (manager == null) {
                    viewModelState.update {
                        it.copy(
                            vehicleInfo = null,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    return@collectLatest
                }

                viewModelState.update {
                    it.copy(
                        vehicleInfo = null,
                        isLoading = true,
                        errorMessage = null
                    )
                }

                try {
                    val info =  repository.getVehicleInfo(
                        manager
                    )
                    viewModelState.update {
                        it.copy(
                            vehicleInfo = info,
                            isLoading = false
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: SecurityException) {
                    showError(
                        "Vehicle information permission denied"
                    )
                } catch (e: Exception) {
                    showError(
                        e.message ?: "Unable to read vehicle data"
                    )
                }
            }
        }
    }

    private fun showError(message: String) {
        viewModelState.update {
            it.copy(
                isLoading = false,
                vehicleInfo = null,
                errorMessage = message
            )
        }
    }

    fun reconnect() {
        connection.disconnect()
        connection.connect()
    }

    fun disconnect() {
        connection.disconnect()
    }

    override fun onCleared() {
        connection.disconnect()
        super.onCleared()
    }
}

data class MyViewModelState(
    val isLoading: Boolean? = false,
    val connectionState: CarConnectionState = CarConnectionState.Disconnected,
    val vehicleInfo: VehicleInfo? = null,
    val errorMessage: String? = null
){
    fun uiState() = MyUiState(
        isLoading = isLoading,
        connectionState = connectionState,
        vehicleInfo = vehicleInfo,
        errorMessage = errorMessage
    )
}

data class MyUiState(
    val isLoading: Boolean?,
    val connectionState: CarConnectionState,
    val vehicleInfo: VehicleInfo?,
    val errorMessage: String?
)