package com.nabethse.integrador.core.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurityManager(context: Context) {
    private val sharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
    }

    fun saveToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString("auth_token", null)
    }

    fun saveLastInteractionTime(time: Long) {
        sharedPreferences.edit().putLong("last_interaction", time).apply()
    }

    fun getLastInteractionTime(): Long {
        return sharedPreferences.getLong("last_interaction", 0L)
    }

    fun populateSensitiveData() {
        sharedPreferences.edit()
            .putString("user_full_name", "Juan Pérez")
            .putString("user_email", "juan.perez@example.com")
            .putString("user_phone", "+123456789")
            .putString("credit_card_mask", "**** **** **** 1234")
            .apply()
    }

    fun getSensitiveData(): Map<String, String?> {
        return mapOf(
            "Nombre" to sharedPreferences.getString("user_full_name", null),
            "Email" to sharedPreferences.getString("user_email", null),
            "Teléfono" to sharedPreferences.getString("user_phone", null),
            "Tarjeta" to sharedPreferences.getString("credit_card_mask", null)
        )
    }

    fun clearSensitiveData() {
        sharedPreferences.edit()
            .remove("user_full_name")
            .remove("user_email")
            .remove("user_phone")
            .remove("credit_card_mask")
            .apply()
    }

    fun clearData() {
        sharedPreferences.edit().clear().apply()
    }
}
