package com.example.rentdrive.data.remote

import com.example.rentdrive.data.model.ApiResponse
import com.example.rentdrive.data.model.AuthData
import com.example.rentdrive.data.model.CategoryDto
import com.example.rentdrive.data.model.CategoryRequest
import com.example.rentdrive.data.model.CreateRentalRequest
import com.example.rentdrive.data.model.CreateReturnRequest
import com.example.rentdrive.data.model.CreateUserRequest
import com.example.rentdrive.data.model.LoginRequest
import com.example.rentdrive.data.model.RefreshData
import com.example.rentdrive.data.model.RefreshTokenRequest
import com.example.rentdrive.data.model.RegisterRequest
import com.example.rentdrive.data.model.RentalDto
import com.example.rentdrive.data.model.ReturnDto
import com.example.rentdrive.data.model.UpdateProfileRequest
import com.example.rentdrive.data.model.UpdateRentalStatusRequest
import com.example.rentdrive.data.model.UpdateReturnRequest
import com.example.rentdrive.data.model.UpdateUserRequest
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.data.model.VehicleDto
import com.example.rentdrive.data.model.VehicleRequest
import com.example.rentdrive.data.model.VerifyUserRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface TokenRefreshApiService {
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshData>>
}

interface RentDriveApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Any>>

    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @Multipart
    @POST("profile/verification")
    suspend fun submitVerification(
        @Part("alamat") alamat: RequestBody,
        @Part("no_ktp") noKtp: RequestBody,
        @Part("no_sim") noSim: RequestBody,
        @Part fotoKtp: MultipartBody.Part?,
        @Part fotoSim: MultipartBody.Part?
    ): Response<ApiResponse<UserDto>>

    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("status_verifikasi") statusVerifikasi: String? = null
    ): Response<ApiResponse<List<UserDto>>>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<ApiResponse<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UpdateUserRequest
    ): Response<ApiResponse<UserDto>>
