package com.jagadesh.noteKeepingApp.dto

import jakarta.validation.constraints.Email

data class LoginRequestDto(
    val email: String,
    val password: String
)
