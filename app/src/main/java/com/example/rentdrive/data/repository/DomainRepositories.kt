package com.example.rentdrive.data.repository

import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.data.model.CategoryRequest
import com.example.rentdrive.data.model.CreateRentalRequest
import com.example.rentdrive.data.model.CreateReturnRequest
import com.example.rentdrive.data.model.CreateUserRequest
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.data.model.UpdateRentalStatusRequest
import com.example.rentdrive.data.model.UpdateReturnRequest
import com.example.rentdrive.data.model.UpdateUserRequest
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.data.model.VehicleRequest
import com.example.rentdrive.data.model.VerifyUserRequest
import com.example.rentdrive.data.remote.RentDriveApiService

class UserRepository(private val api: RentDriveApiService) {
    suspend fun getUsers(
        search: String? = null,
        statusVerifikasi: String? = null
    ): Resource<List<UserDto>> = safeApiCall {
        api.getUsers(
            search = search?.takeIf { it.isNotBlank() },
            statusVerifikasi = statusVerifikasi?.takeIf { it.isNotBlank() && it != "Semua" }
        )
    }

    suspend fun createUser(request: CreateUserRequest): Resource<UserDto> =
        safeApiCall { api.createUser(request) }

    suspend fun updateUser(id: Int, request: UpdateUserRequest): Resource<UserDto> =
        safeApiCall { api.updateUser(id, request) }

    suspend fun verifyUser(id: Int, statusVerifikasi: String): Resource<UserDto> =
        safeApiCall { api.verifyUser(id, VerifyUserRequest(statusVerifikasi)) }

    suspend fun deleteUser(id: Int): Resource<String> =
        safeUnitApiCall { api.deleteUser(id) }
}

class CategoryRepository(private val api: RentDriveApiService) {
    suspend fun getCategories(search: String? = null): Resource<List<CategoryDto>> =
        safeApiCall { api.getCategories(search?.takeIf { it.isNotBlank() }) }

    suspend fun createCategory(request: CategoryRequest): Resource<CategoryDto> =
        safeApiCall { api.createCategory(request) }

    suspend fun updateCategory(id: Int, request: CategoryRequest): Resource<CategoryDto> =
        safeApiCall { api.updateCategory(id, request) }

    suspend fun deleteCategory(id: Int): Resource<String> =
        safeUnitApiCall { api.deleteCategory(id) }
}

class VehicleRepository(private val api: RentDriveApiService) {
    suspend fun getVehicles(
        search: String? = null,
        categoryId: Int? = null,
        status: String? = null
    ): Resource<List<VehicleDto>> = safeApiCall {
        api.getVehicles(
            search = search?.takeIf { it.isNotBlank() },
            categoryId = categoryId,
            status = status?.takeIf { it.isNotBlank() && it != "Semua" }
        )
    }

    suspend fun getVehicleById(id: Int): Resource<VehicleDto> =
        safeApiCall { api.getVehicleById(id) }

    suspend fun createVehicle(request: VehicleRequest): Resource<VehicleDto> =
        safeApiCall { api.createVehicle(request) }

    suspend fun updateVehicle(id: Int, request: VehicleRequest): Resource<VehicleDto> =
        safeApiCall { api.updateVehicle(id, request) }

    suspend fun deleteVehicle(id: Int): Resource<String> =
        safeUnitApiCall { api.deleteVehicle(id) }
}

class RentalRepository(private val api: RentDriveApiService) {
    suspend fun getRentals(
        search: String? = null,
        status: String? = null
    ): Resource<List<RentalDto>> = safeApiCall {
        api.getRentals(
            search = search?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() && it != "Semua" }
        )
    }

    suspend fun getRentalById(id: Int): Resource<RentalDto> =
        safeApiCall { api.getRentalById(id) }

    suspend fun createRental(request: CreateRentalRequest): Resource<RentalDto> =
        safeApiCall { api.createRental(request) }

    suspend fun updateRentalStatus(id: Int, statusSewa: String): Resource<RentalDto> =
        safeApiCall { api.updateRentalStatus(id, UpdateRentalStatusRequest(statusSewa)) }

    suspend fun cancelRental(id: Int): Resource<RentalDto> =
        safeApiCall { api.cancelRental(id) }

    suspend fun deleteRental(id: Int): Resource<String> =
        safeUnitApiCall { api.deleteRental(id) }
}

class ReturnRepository(private val api: RentDriveApiService) {
    suspend fun getReturns(search: String? = null): Resource<List<ReturnDto>> =
        safeApiCall { api.getReturns(search?.takeIf { it.isNotBlank() }) }

    suspend fun createReturn(request: CreateReturnRequest): Resource<ReturnDto> =
        safeApiCall { api.createReturn(request) }

    suspend fun updateReturn(
        id: Int,
        kondisiKendaraan: String,
        biayaKerusakan: Double
    ): Resource<ReturnDto> = safeApiCall {
        api.updateReturn(id, UpdateReturnRequest(kondisiKendaraan, biayaKerusakan))
    }

    suspend fun deleteReturn(id: Int): Resource<String> =
        safeUnitApiCall { api.deleteReturn(id) }
}
