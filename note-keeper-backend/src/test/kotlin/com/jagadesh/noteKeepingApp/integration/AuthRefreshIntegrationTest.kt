package com.jagadesh.noteKeepingApp.integration

import org.springframework.http.MediaType
import com.jagadesh.noteKeepingApp.model.RefreshToken
import com.jagadesh.noteKeepingApp.repository.RefreshTokenRepo
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.Test

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class AuthRefreshIntegrationTest {

    val email: String = "test@mail.com"
    val refreshToken: String = "testToken"
    val expiresIn: Instant = Instant.now().plus(7L, ChronoUnit.DAYS)

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var refreshtokenRepo: RefreshTokenRepo

    companion object {
        @Container
        val mongoContainer = MongoDBContainer("mongo:6.0")

        @JvmStatic
        @DynamicPropertySource
        fun mongoProps(registry: DynamicPropertyRegistry) {
            registry.add("spring.data.mongodb.uri", mongoContainer::getReplicaSetUrl)
        }
    }

    @BeforeEach
    fun cleanDB() {
        refreshtokenRepo.deleteAll()
    }

    private fun saveTokenToDb(token: String, email: String, expiredIn: Instant) {
        refreshtokenRepo.save(
            RefreshToken(
                token = token,
                userEmail = email,
                expiresIn = expiredIn
            )
        )
    }

    @Test
    fun `refresh returns new tokens on valid input token`() {
        saveTokenToDb(refreshToken, email, expiresIn)

        val requestJson = """
            {
                "refreshToken":"$refreshToken"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/refresh") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.accessToken").exists()
            jsonPath("$.refreshToken").exists()
        }
    }

    @Test
    fun `refresh fails on invalid input token`() {
        val requestJson = """
            {
                "refreshToken":"$refreshToken"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/refresh") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isForbidden() }
            jsonPath("$.exception").exists()
        }
    }

    @Test
    fun `refresh fails on expired input token`() {
        saveTokenToDb(refreshToken, email, Instant.now())

        val requestJson = """
            {
                "refreshToken":"$refreshToken"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/refresh") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isForbidden() }
            jsonPath("$.exception").exists()
        }
    }
}