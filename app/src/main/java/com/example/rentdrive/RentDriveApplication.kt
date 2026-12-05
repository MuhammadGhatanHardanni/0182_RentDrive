package com.example.rentdrive

import android.app.Application
import com.example.rentdrive.data.local.LocalFileStorageManager
import com.example.rentdrive.data.local.SessionManager
import com.example.rentdrive.data.remote.RentDriveApiService
import com.example.rentdrive.data.remote.RetrofitClient
import com.example.rentdrive.data.repository.AuthRepository
import com.example.rentdrive.data.repository.CategoryRepository
import com.example.rentdrive.data.repository.RentalRepository
import com.example.rentdrive.data.repository.ReturnRepository
import com.example.rentdrive.data.repository.UserRepository
import com.example.rentdrive.data.repository.VehicleRepository

class AppContainer(application: Application) {
    val sessionManager: SessionManager = SessionManager(application)
    val localFileStorageManager: LocalFileStorageManager = LocalFileStorageManager(application)
    val apiService: RentDriveApiService = RetrofitClient.createApiService(sessionManager)

    val authRepository: AuthRepository = AuthRepository(apiService, sessionManager)
    val userRepository: UserRepository = UserRepository(apiService)
    val categoryRepository: CategoryRepository = CategoryRepository(apiService)
    val vehicleRepository: VehicleRepository = VehicleRepository(apiService)
    val rentalRepository: RentalRepository = RentalRepository(apiService)
    val returnRepository: ReturnRepository = ReturnRepository(apiService)
}

class RentDriveApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
