package com.jagadesh.noteKeepingApp.integration

import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import com.jagadesh.noteKeepingApp.model.User
import com.jagadesh.noteKeepingApp.repository.UserRepo
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.Test

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class AuthLoginIntegrationTest {
    val email: String = "test@email.com"
    val password: String = "testPassword123"

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var userRepo: UserRepo

    @Autowired
    lateinit var passwordEncoder: PasswordEncoder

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
    fun cleanDb() {
        userRepo.deleteAll()
    }

    private fun saveUser(email: String, rawPassword: String) {
        userRepo.save(
            User(
                email = email,
                password = passwordEncoder.encode(rawPassword),
                username = "testUser"
            )
        )
    }

    @Test
    fun `login succeeds with valid credentials`() {
        saveUser(email,password)

        val requestJson = """
            {
                "email":"$email",
                "password":"$password",
                "username":"testUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/login") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.accessToken").exists()
            jsonPath("$.refreshToken").exists()
        }
    }

    @Test
    fun `login fails with invalid email`() {
        val requestJson = """
            {
                "email":"$email",
                "password":"$password",
                "username":"testUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/login") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isForbidden() }
            jsonPath("$.exception").exists()
        }
    }

    @Test
    fun `login fails with incorrect password`() {
        saveUser(email,password)
        val requestJson = """
            {
                "email":"$email",
                "password":"${password}123",
                "username":"testUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/login") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isForbidden() }
            jsonPath("$.exception").exists()
        }
    }
}