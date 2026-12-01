package com.example.carinfo

import com.example.carinfo.data.VehicleInfoRepository
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel


val appModule = module {
    single<VehicleInfoRepository> {
        VehicleInfoRepository()
    }

    factory {
        CarServiceConnection(
            context = androidContext()
        )
    }

    viewModel {
        CarInfoViewModel(
            application = androidApplication(),
            repository = get(),
            connection = get()
        )
    }
}