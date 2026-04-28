package com.jagadesh.noteKeepingApp.unit

import com.jagadesh.noteKeepingApp.exception.InvalidUserException
import com.jagadesh.noteKeepingApp.model.RefreshToken
import com.jagadesh.noteKeepingApp.repository.RefreshTokenRepo
import com.jagadesh.noteKeepingApp.service.RefreshTokenService
import com.mongodb.assertions.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockitoExtension::class)
class RefreshTokenServiceTest {
    @Mock
    lateinit var refreshTokenRepo: RefreshTokenRepo

    @InjectMocks
    lateinit var service: RefreshTokenService

    @Test
    fun `generateRefreshToken creates and saves token`() {
        val email = "example@gmail.com"

        whenever(refreshTokenRepo.save(any<RefreshToken>()))
            .thenAnswer { it.arguments[0] as RefreshToken }

        val token = service.generateRefreshToken(email)

        assertEquals(email, token.userEmail)
        assertNotNull(token.token)
        assertTrue(token.expiresIn.isAfter(Instant.now()))

        verify(refreshTokenRepo).save(any<RefreshToken>())
    }

    @Test
    fun `validateRefreshToken validates valid token`() {
        val refreshToken: RefreshToken = RefreshToken(
            token = "validRefreshToken",
            userEmail = "validUserEmail",
            expiresIn = Instant.now().plus(7L, ChronoUnit.DAYS)
        )

        whenever(refreshTokenRepo.findByToken(refreshToken.token)).thenReturn(refreshToken)

        val validatedRefreshToken = service.validateRefreshToken(refreshToken.token)

        assertEquals(refreshToken.userEmail, validatedRefreshToken.userEmail)
        assertTrue(validatedRefreshToken.expiresIn.isAfter(Instant.now()))
        assertNotNull(validatedRefreshToken.token)
    }

    @Test
    fun `validateRefreshToken invalidates invalid token`() {
        whenever(refreshTokenRepo.findByToken("invalidToken"))
            .thenReturn(null)

        assertThrows<InvalidUserException> {
            service.validateRefreshToken("invalidToken")
        }
    }

    @Test
    fun `validateRefreshToken invalidates expired token` () {
        val expiredToken: RefreshToken = RefreshToken(
            token = "validRefreshToken",
            userEmail = "validUserEmail",
            expiresIn = Instant.now().minus(7L, ChronoUnit.DAYS)
        )

        whenever(refreshTokenRepo.findByToken(expiredToken.token))
            .thenReturn(expiredToken)
        assertThrows<InvalidUserException> {
            val refreshToken = service.validateRefreshToken(expiredToken.token)
        }
    }

    @Test
    fun `deleteToken deletes the valid token`() {
        val refreshToken: RefreshToken = RefreshToken(
            token = "validRefreshToken",
            userEmail = "validUserEmail",
            expiresIn = Instant.now().plus(7L, ChronoUnit.DAYS)
        )

        whenever(refreshTokenRepo.findByToken(refreshToken.token))
            .thenReturn(refreshToken)

        service.deleteToken(refreshToken.token)

        verify(refreshTokenRepo).delete(refreshToken)
    }

    @Test
    fun `deleteToken does nothing for invalid token`() {
        whenever(refreshTokenRepo.findByToken("missingToken"))
            .thenReturn(null)

        service.deleteToken("missingToken")

        verify(refreshTokenRepo, never()).delete(any())
    }
}