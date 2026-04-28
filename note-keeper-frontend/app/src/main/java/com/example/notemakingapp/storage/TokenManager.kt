package com.example.notemakingapp.storage

import android.content.Context
import com.example.notemakingapp.model.RefreshTokenRequest
import com.example.notemakingapp.network.RetrofitClient

object TokenManager {

    private const val PREF_NAME = "auth_prefs"
    private const val ACCESS_TOKEN = "access_token"
    private const val REFRESH_TOKEN = "refresh_token"
    private const val ACCESS_TOKEN_EXPIRY = "access_token_expiry"

    fun saveTokens(context: Context, accessToken: String, refreshToken: String, expiryTime: Long) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(ACCESS_TOKEN, accessToken)
            .putString(REFRESH_TOKEN, refreshToken)
            .putLong(ACCESS_TOKEN_EXPIRY, expiryTime)
            .commit()
    }

    suspend fun getAccessToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val expiry = prefs.getLong(ACCESS_TOKEN_EXPIRY, 0)

        if (expiry > System.currentTimeMillis()) {
            return prefs.getString(ACCESS_TOKEN, null)
        }

        val refreshed = refreshAccessToken(context)
        if (refreshed) {
            return prefs.getString(ACCESS_TOKEN, null)
        }
        return null
    }

    suspend fun refreshAccessToken(context: Context): Boolean {

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val refreshToken = prefs.getString(REFRESH_TOKEN, null)
            ?: return false

        return try {
            val response = RetrofitClient.apiService.getNewAccessToken(
                RefreshTokenRequest(refreshToken)
            )

            if (response.isSuccessful) {
                val body = response.body() ?: return false
                val expiry = extractExpiry(body.accessToken)

                prefs.edit()
                    .putString(ACCESS_TOKEN, body.accessToken)
                    .putString(REFRESH_TOKEN, body.refreshToken)
                    .putLong(ACCESS_TOKEN_EXPIRY, expiry)
                    .commit()
                true
            } else {
                false
            }

        } catch (e: Exception) {
            false
        }
    }

    fun extractExpiry(token: String): Long {
        val parts = token.split(".")
        val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.DEFAULT))
        val json = org.json.JSONObject(payload)
        return json.getLong("exp") * 1000
    }

    fun clearTokens(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
    }

    fun getRefreshToken(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val refreshToken: String = prefs.getString(REFRESH_TOKEN, null)
            ?: "null"
        return refreshToken
    }
}