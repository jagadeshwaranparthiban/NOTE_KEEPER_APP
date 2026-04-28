package com.jagadesh.noteKeepingApp.controller

import com.jagadesh.noteKeepingApp.dto.AuthResponseDto
import com.jagadesh.noteKeepingApp.dto.LoginRequestDto
import com.jagadesh.noteKeepingApp.dto.RefreshTokenRequestDto
import com.jagadesh.noteKeepingApp.dto.SuccessResponse
import com.jagadesh.noteKeepingApp.dto.RegistrationRequestDto
import com.jagadesh.noteKeepingApp.service.AuthService
import com.jagadesh.noteKeepingApp.service.RefreshTokenService
import com.jagadesh.noteKeepingApp.util.JwtUtil
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private var authService: AuthService
    private var refreshTokenService: RefreshTokenService
    private var jwtUtil: JwtUtil

    constructor(authService: AuthService, refreshTokenService: RefreshTokenService, jwtUtil: JwtUtil) {
        this.authService = authService
        this.refreshTokenService = refreshTokenService
        this.jwtUtil = jwtUtil
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@RequestBody registrationRequestDto: RegistrationRequestDto): SuccessResponse {
        return authService.registerUser(
            registrationRequestDto.username,
            registrationRequestDto.email,
            registrationRequestDto.password,
        )
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@RequestBody registrationRequestDto: LoginRequestDto): AuthResponseDto {
        return authService.loginUser(
            registrationRequestDto.email,
            registrationRequestDto.password,
        )
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    fun refresh(@RequestBody refreshTokenRequestDto: RefreshTokenRequestDto): AuthResponseDto {
        val storedToken = refreshTokenService.validateRefreshToken(refreshTokenRequestDto.refreshToken)
        val accessToken = jwtUtil.generateAccessToken(storedToken.userEmail)

        refreshTokenService.deleteToken(storedToken.token)
        val newRefreshToken = refreshTokenService.generateRefreshToken(storedToken.userEmail)

        return AuthResponseDto(
            accessToken = accessToken.get("accessToken").toString(),
            refreshToken = newRefreshToken.get("refreshToken").toString(),
            expiryTime = newRefreshToken.get("expiryTime") as Long
        )
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    fun logout(@RequestBody refreshTokenRequestDto: RefreshTokenRequestDto) {
        refreshTokenService.deleteToken(refreshTokenRequestDto.refreshToken)
    }
}