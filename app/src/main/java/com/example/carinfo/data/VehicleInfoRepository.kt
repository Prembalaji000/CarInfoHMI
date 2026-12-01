package com.example.carinfo.data

import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import com.example.carinfo.domin.VehicleInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VehicleInfoRepository {

    suspend fun getVehicleInfo(
        manager: CarPropertyManager
    ): VehicleInfo = withContext(Dispatchers.IO) {
        VehicleInfo(
            manufacturer = readProperty(
                manager,
                String::class.java,
                VehiclePropertyIds.INFO_MAKE
            ),
            model = readProperty(
                manager,
                String::class.java,
                VehiclePropertyIds.INFO_MODEL
            ),
            modelYear = readProperty(
                manager,
                Int::class.javaObjectType,
                VehiclePropertyIds.INFO_MODEL_YEAR
            )
        )
    }

    private fun <T> readProperty(
        manager: CarPropertyManager,
        type: Class<T>,
        propertyId: Int
    ): T? {
        return try {
            val property =   manager.getProperty(
                type,
                propertyId,
                0
            )
            if (property?.status == CarPropertyValue.STATUS_AVAILABLE) {
                property.value
            } else {
                null
            }
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}