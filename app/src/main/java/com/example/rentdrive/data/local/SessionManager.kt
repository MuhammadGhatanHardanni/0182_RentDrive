package com.example.rentdrive.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.rentdrive.data.model.UserDto
import com.example.rentdrive.utils.AppConstants
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: Int = 0,
    val namaLengkap: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val alamat: String = "",
    val statusVerifikasi: String = AppConstants.VerificationStatus.BELUM,
    val role: String = ""
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && role.isNotBlank()

    val isAdmin: Boolean
        get() = role.equals(AppConstants.Roles.ADMIN, ignoreCase = true)

    val isVerified: Boolean
        get() = isAdmin || statusVerifikasi.equals(AppConstants.VerificationStatus.TERVERIFIKASI, ignoreCase = true)
}

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context.applicationContext)

    private val _sessionState = MutableStateFlow(readSession())
    val sessionState: StateFlow<UserSession> = _sessionState.asStateFlow()

    private val _sessionExpiredEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<String> = _sessionExpiredEvent.asSharedFlow()

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun readSession(): UserSession {
        return UserSession(
            accessToken = prefs.getString(KEY_ACCESS_TOKEN, "").orEmpty(),
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty(),
            userId = prefs.getInt(KEY_USER_ID, 0),
            namaLengkap = prefs.getString(KEY_USER_NAME, "").orEmpty(),
            email = prefs.getString(KEY_USER_EMAIL, "").orEmpty(),
            noTelepon = prefs.getString(KEY_USER_PHONE, "").orEmpty(),
            alamat = prefs.getString(KEY_USER_ADDRESS, "").orEmpty(),
            statusVerifikasi = prefs.getString(KEY_USER_VERIFICATION, AppConstants.VerificationStatus.BELUM)
                ?: AppConstants.VerificationStatus.BELUM,
            role = prefs.getString(KEY_USER_ROLE, "").orEmpty()
        )
    }

    fun saveAuthSession(accessToken: String, refreshToken: String, user: UserDto) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.namaLengkap)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.noTelepon)
            .putString(KEY_USER_ADDRESS, user.alamat.orEmpty())
            .putString(KEY_USER_VERIFICATION, user.statusVerifikasi)
            .putString(KEY_USER_ROLE, user.role)
            .apply()
        _sessionState.value = readSession()
    }

    fun updateTokens(accessToken: String, refreshToken: String? = null) {
        val editor = prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken)
        if (!refreshToken.isNullOrBlank()) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        }
        editor.apply()
        _sessionState.value = readSession()
    }

    fun updateUserProfile(user: UserDto) {
        prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.namaLengkap)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.noTelepon)
            .putString(KEY_USER_ADDRESS, user.alamat.orEmpty())
            .putString(KEY_USER_VERIFICATION, user.statusVerifikasi)
            .putString(KEY_USER_ROLE, user.role)
            .apply()
        _sessionState.value = readSession()
    }

    fun getAccessToken(): String = prefs.getString(KEY_ACCESS_TOKEN, "").orEmpty()

    fun getRefreshToken(): String = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty()

    fun clearSession() {
        prefs.edit().clear().apply()
        _sessionState.value = UserSession()
    }

    fun clearSessionAndNotifyExpired(message: String = "Masa sesi telah berakhir. Silakan masuk kembali.") {
        clearSession()
        _sessionExpiredEvent.tryEmit(message)
    }

    companion object {
        private const val PREFS_FILE_NAME = "rentdrive_secure_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_ADDRESS = "user_address"
        private const val KEY_USER_VERIFICATION = "user_verification"
        private const val KEY_USER_ROLE = "user_role"
    }
}
