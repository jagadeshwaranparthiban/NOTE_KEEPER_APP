package com.jagadesh.noteKeepingApp.service

import com.jagadesh.noteKeepingApp.exception.InvalidRefreshTokenException
import com.jagadesh.noteKeepingApp.exception.InvalidUserException
import com.jagadesh.noteKeepingApp.model.RefreshToken
import com.jagadesh.noteKeepingApp.repository.RefreshTokenRepo
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Service
class RefreshTokenService {
    private var refreshTokenRepo: RefreshTokenRepo
    private val refreshTokenValidityDays = 7L

    constructor(refreshTokenRepo: RefreshTokenRepo) {
        this.refreshTokenRepo = refreshTokenRepo
    }

    fun generateRefreshToken(email: String): Map<String, Any> {
        val map: MutableMap<String,Any> = hashMapOf()
        val token = UUID.randomUUID().toString().replace("-","")
        val expiry = Instant.now().plus(refreshTokenValidityDays, ChronoUnit.DAYS) //7 days

        val newRefreshToken: RefreshToken = RefreshToken(
            userEmail = email,
            token = token,
            expiresIn = expiry
        ).also {
            refreshTokenRepo.save(it)
        }

        map["refreshToken"] = token
        map["expiryTime"] = expiry.toEpochMilli()
        return map
    }

    fun validateRefreshToken(token: String): RefreshToken {
        val refreshToken = refreshTokenRepo.findByToken(token)
            ?: throw InvalidRefreshTokenException("Invalid refresh token")

        if(refreshToken.expiresIn.isBefore(Instant.now())) {
            refreshTokenRepo.deleteByUserEmail(refreshToken.userEmail)
            throw InvalidRefreshTokenException("Refresh token expired")
        }

        return refreshToken
    }

    fun deleteToken(token: String) {
        refreshTokenRepo.findByToken(token)?.let {
            refreshTokenRepo.delete(it)
        }
    }
}