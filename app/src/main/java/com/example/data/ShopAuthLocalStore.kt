package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.shopAuthDataStore: DataStore<Preferences> by preferencesDataStore(name = "dukanmitra_shop_auth")

data class LocalShopAuthState(
    val isRegistered: Boolean = false,
    val loginId: String = "",
    val mobile: String = "",
    val pendingShopName: String = "",
    val pendingAddress: String = "",
    val pendingUpiId: String = "",
    val requireLockOnOpen: Boolean = true,
    val languageCode: String = "en"
)

class ShopAuthLocalStore(private val context: Context) {

    private object Keys {
        val LOGIN_ID = stringPreferencesKey("login_id")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val PASSWORD_SALT = stringPreferencesKey("password_salt")
        val MOBILE = stringPreferencesKey("mobile")
        val RECOVERY_PIN_HASH = stringPreferencesKey("recovery_pin_hash")
        val PENDING_SHOP_NAME = stringPreferencesKey("pending_shop_name")
        val PENDING_ADDRESS = stringPreferencesKey("pending_address")
        val PENDING_UPI_ID = stringPreferencesKey("pending_upi_id")
        val REQUIRE_LOCK_ON_OPEN = booleanPreferencesKey("require_lock_on_open")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val authState: Flow<LocalShopAuthState> = context.shopAuthDataStore.data.map { prefs ->
        val loginId = prefs[Keys.LOGIN_ID].orEmpty()
        val hash = prefs[Keys.PASSWORD_HASH].orEmpty()
        LocalShopAuthState(
            isRegistered = loginId.isNotBlank() && hash.isNotBlank(),
            loginId = loginId,
            mobile = prefs[Keys.MOBILE].orEmpty(),
            pendingShopName = prefs[Keys.PENDING_SHOP_NAME].orEmpty(),
            pendingAddress = prefs[Keys.PENDING_ADDRESS].orEmpty(),
            pendingUpiId = prefs[Keys.PENDING_UPI_ID].orEmpty(),
            requireLockOnOpen = prefs[Keys.REQUIRE_LOCK_ON_OPEN] ?: true,
            languageCode = prefs[Keys.APP_LANGUAGE] ?: "en"
        )
    }

    suspend fun registerShopCredentials(
        loginId: String,
        password: String,
        mobile: String,
        recoveryPin: String,
        shopName: String,
        address: String,
        upiId: String
    ) {
        val salt = generateSalt()
        val passHash = sha256(salt + ":" + password)
        val pinHash = sha256(salt + ":" + recoveryPin.trim())
        context.shopAuthDataStore.edit { prefs ->
            prefs[Keys.LOGIN_ID] = loginId.trim()
            prefs[Keys.PASSWORD_SALT] = salt
            prefs[Keys.PASSWORD_HASH] = passHash
            prefs[Keys.MOBILE] = mobile.trim()
            prefs[Keys.RECOVERY_PIN_HASH] = pinHash
            prefs[Keys.PENDING_SHOP_NAME] = shopName.trim()
            prefs[Keys.PENDING_ADDRESS] = address.trim()
            prefs[Keys.PENDING_UPI_ID] = upiId.trim()
            prefs[Keys.REQUIRE_LOCK_ON_OPEN] = true
        }
    }

    suspend fun verifyLogin(loginId: String, password: String): Boolean {
        val prefs = context.shopAuthDataStore.data.first()
        val savedId = prefs[Keys.LOGIN_ID].orEmpty()
        val savedSalt = prefs[Keys.PASSWORD_SALT].orEmpty()
        val savedHash = prefs[Keys.PASSWORD_HASH].orEmpty()
        if (savedId.isBlank() || savedSalt.isBlank() || savedHash.isBlank()) return false
        if (!savedId.equals(loginId.trim(), ignoreCase = true)) return false
        return sha256("$savedSalt:$password") == savedHash
    }

    suspend fun resetPassword(
        loginId: String,
        mobile: String,
        recoveryPin: String,
        newPassword: String
    ): Result<Unit> {
        val prefs = context.shopAuthDataStore.data.first()
        val savedId = prefs[Keys.LOGIN_ID].orEmpty()
        val savedMobile = prefs[Keys.MOBILE].orEmpty()
        val savedSalt = prefs[Keys.PASSWORD_SALT].orEmpty()
        val savedPinHash = prefs[Keys.RECOVERY_PIN_HASH].orEmpty()

        if (savedId.isBlank()) {
            return Result.failure(IllegalStateException("No local shop account registered yet. Please register first."))
        }
        if (!savedId.equals(loginId.trim(), ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Login ID does not match registered shop ID."))
        }
        if (savedMobile != mobile.trim()) {
            return Result.failure(IllegalArgumentException("Mobile number does not match registered shop mobile."))
        }
        if (sha256("$savedSalt:${recoveryPin.trim()}") != savedPinHash) {
            return Result.failure(IllegalArgumentException("Invalid recovery PIN."))
        }

        val newSalt = generateSalt()
        val newPassHash = sha256("$newSalt:$newPassword")
        val newPinHash = sha256("$newSalt:${recoveryPin.trim()}")
        context.shopAuthDataStore.edit { mutable ->
            mutable[Keys.PASSWORD_SALT] = newSalt
            mutable[Keys.PASSWORD_HASH] = newPassHash
            mutable[Keys.RECOVERY_PIN_HASH] = newPinHash
        }
        return Result.success(Unit)
    }

    suspend fun setRequireLockOnOpen(enabled: Boolean) {
        context.shopAuthDataStore.edit { prefs ->
            prefs[Keys.REQUIRE_LOCK_ON_OPEN] = enabled
        }
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.shopAuthDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = languageCode
        }
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
