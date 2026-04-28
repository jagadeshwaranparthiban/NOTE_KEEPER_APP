package com.jagadesh.noteKeepingApp.dto

data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val expiryTime: Long
)
