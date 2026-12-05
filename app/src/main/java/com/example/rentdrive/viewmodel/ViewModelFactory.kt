package com.example.rentdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.rentdrive.AppContainer

class RentDriveViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository, container.sessionManager) as T

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.authRepository) as T

            modelClass.isAssignableFrom(UserManagementViewModel::class.java) ->
                UserManagementViewModel(container.userRepository, container.sessionManager) as T

            modelClass.isAssignableFrom(CategoryViewModel::class.java) ->
                CategoryViewModel(container.categoryRepository) as T

            modelClass.isAssignableFrom(VehicleViewModel::class.java) ->
                VehicleViewModel(container.vehicleRepository, container.categoryRepository) as T

            modelClass.isAssignableFrom(RentalViewModel::class.java) ->
                RentalViewModel(container.rentalRepository, container.localFileStorageManager) as T

            modelClass.isAssignableFrom(ReturnViewModel::class.java) ->
                ReturnViewModel(
                    container.returnRepository,
                    container.rentalRepository,
                    container.localFileStorageManager
                ) as T

            modelClass.isAssignableFrom(LocalArchiveViewModel::class.java) ->
                LocalArchiveViewModel(container.localFileStorageManager) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
