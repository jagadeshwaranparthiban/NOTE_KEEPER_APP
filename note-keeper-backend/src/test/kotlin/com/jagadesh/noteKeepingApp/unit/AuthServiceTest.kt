package com.jagadesh.noteKeepingApp.unit

import com.jagadesh.noteKeepingApp.exception.InvalidUserException
import com.jagadesh.noteKeepingApp.model.RefreshToken
import com.jagadesh.noteKeepingApp.model.User
import com.jagadesh.noteKeepingApp.repository.UserRepo
import com.jagadesh.noteKeepingApp.service.AuthService
import com.jagadesh.noteKeepingApp.service.RefreshTokenService
import com.jagadesh.noteKeepingApp.util.JwtUtil
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.crypto.password.PasswordEncoder
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
class AuthServiceTest() {
    @Mock
    lateinit var jwtUtil: JwtUtil

    @Mock
    lateinit var userRepo: UserRepo

    @Mock
    lateinit var passwordEncoder: PasswordEncoder

    @Mock
    lateinit var refreshTokenService: RefreshTokenService

    @InjectMocks
    lateinit var authService: AuthService

    @Test
    fun `loginUser returns tokens when credentials are valid`(): Unit {
        val email: String = "example@gmail.com"
        val rawPassword: String = "password123"
        val encodedPassword: String = "encodedPassword"
        val accessToken: String = "accessTokenForEmail"
        val refreshTokenValue: String = "refreshTokenForEmail"

        val user: User = User(
            email = email,
            password = encodedPassword,
            username = "test",
        )

        whenever(userRepo.findByEmail(email)).thenReturn(user)
        whenever(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true)
        whenever(jwtUtil.generateAccessToken(email)).thenReturn(accessToken)
        whenever(refreshTokenService.generateRefreshToken(email))
            .thenReturn(RefreshToken(
                userEmail = email,
                token = refreshTokenValue,
                expiresIn = Instant.now().plus(7L, ChronoUnit.DAYS)
            ))

        val response = authService.loginUser(email, rawPassword)

        assertEquals(accessToken, response.accessToken)
        assertEquals(refreshTokenValue, response.refreshToken)

        verify(jwtUtil).generateAccessToken(email)
        verify(refreshTokenService).generateRefreshToken(email)
    }

    @Test
    fun `loginUser throws exception when user does not exist`() {
        whenever(userRepo.findByEmail("missing@mail.com")).thenReturn(null)

        assertThrows<InvalidUserException> {
            authService.loginUser("missing@mail.com", "password")
        }

        verify(jwtUtil, never()).generateAccessToken(any())
        verify(refreshTokenService, never()).generateRefreshToken(any())
    }

    @Test
    fun `loginUser throws exception when password is invalid`() {
        val user = User(
            email = "test@mail.com",
            password = "encoded-pass",
            username = "test"
        )

        whenever(userRepo.findByEmail("test@mail.com")).thenReturn(user)
        whenever(passwordEncoder.matches("wrong-pass", "encoded-pass")).thenReturn(false)

        assertThrows<InvalidUserException> {
            authService.loginUser("test@mail.com", "wrong-pass")
        }

        verify(jwtUtil, never()).generateAccessToken(any())
        verify(refreshTokenService, never()).generateRefreshToken(any())
    }

}