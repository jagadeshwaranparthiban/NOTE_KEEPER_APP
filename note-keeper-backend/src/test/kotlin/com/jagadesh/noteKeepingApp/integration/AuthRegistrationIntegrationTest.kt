package com.jagadesh.noteKeepingApp.integration

import com.jagadesh.noteKeepingApp.model.User
import org.springframework.test.web.servlet.post
import kotlin.test.assertTrue
import kotlin.test.assertNotEquals
import com.jagadesh.noteKeepingApp.repository.UserRepo
import org.junit.jupiter.api.BeforeEach
import org.springframework.http.MediaType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.Test

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class AuthRegistrationIntegrationTest {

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

    //happy path
    @Test
    fun `register creates new user with encoded password`() {

        val requestJson = """
        {
            "email":"$email",
            "password":"$password",
            "username":"testUser"
        }
    """.trimIndent()

        mockMvc.post("/api/v1/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }
            .andExpect {
                status { isCreated() }
            }

        val savedUser = userRepo.findByEmail(email)
        requireNotNull(savedUser)

        assertTrue(passwordEncoder.matches(password, savedUser.password))
        assertNotEquals(password, savedUser.password)
    }

    //wrong path
    @Test
    fun `register fails when email already exists`() {
        userRepo.save(
            User(
                email = email,
                password = passwordEncoder.encode(password),
                username = "testUser"
            )
        )

        val requestJson = """
            {
                "email":"$email",
                "password":"$password",
                "username":"testUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isConflict() }
        }
    }
}