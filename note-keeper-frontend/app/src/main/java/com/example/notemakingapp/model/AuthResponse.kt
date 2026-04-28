package com.example.notemakingapp.model

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiryTime: Long
)
