package com.jagadesh.noteKeepingApp.service

import com.jagadesh.noteKeepingApp.dto.AuthResponseDto
import com.jagadesh.noteKeepingApp.dto.SuccessResponse
import com.jagadesh.noteKeepingApp.exception.InvalidUserException
import com.jagadesh.noteKeepingApp.exception.UserAlreadyExistsException
import com.jagadesh.noteKeepingApp.model.User
import com.jagadesh.noteKeepingApp.repository.UserRepo
import com.jagadesh.noteKeepingApp.util.JwtUtil
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService {
    private var userRepo: UserRepo
    private var jwtUtil: JwtUtil
    private var refreshTokenService: RefreshTokenService
    private var encoder: PasswordEncoder

    constructor(userRepo: UserRepo, jwtUtil: JwtUtil, encoder: PasswordEncoder, refreshTokenService: RefreshTokenService) {
        this.userRepo = userRepo
        this.jwtUtil = jwtUtil
        this.refreshTokenService = refreshTokenService
        this.encoder = encoder
    }

    fun registerUser(username: String?, email: String, password: String): SuccessResponse {
        val user: User? = userRepo.findByEmail(email)
        if(user != null) {
            throw UserAlreadyExistsException("user with email: $email already exists")
        }

        val newUser: User = User(
            username = username ?: email.split("@")[0],
            email = email,
            password = encoder.encode(password)
        ).also {
            userRepo.save(it)
        }
        return SuccessResponse("User: ${newUser.username} created successfully.")
    }

    fun loginUser(email: String, password: String): AuthResponseDto {
        val existingUser: User = userRepo.findByEmail(email)
            ?: throw InvalidUserException("Invalid credentials")

        if(!encoder.matches(password, existingUser.password)) {
            throw InvalidUserException("Invalid credentials")
        }

        val accessToken = jwtUtil.generateAccessToken(email)
        val refreshToken = refreshTokenService.generateRefreshToken(email)

        return AuthResponseDto(
            accessToken = accessToken.get("accessToken").toString(),
            refreshToken = refreshToken.get("refreshToken").toString(),
            expiryTime = accessToken.get("expiryTime") as Long
        )
    }

}