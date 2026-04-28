package com.jagadesh.noteKeepingApp.integration

import com.jagadesh.noteKeepingApp.model.User
import com.jagadesh.noteKeepingApp.repository.NoteRepo
import com.jagadesh.noteKeepingApp.repository.UserRepo
import com.jagadesh.noteKeepingApp.util.JwtUtil
import io.jsonwebtoken.Jwts
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.util.Date
import kotlin.test.Test

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class SecurityBehaviourIntegrationTest {

    val email: String = "test@mail.com"
    val password: String = "password123"

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var noteRepo: NoteRepo

    @Autowired
    lateinit var userRepo: UserRepo

    @Autowired
    lateinit var jwtUtil: JwtUtil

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
    fun clearDB() {
        userRepo.deleteAll()
    }

    private fun generateValidToken(email: String, password: String): String {
        val user = userRepo.save(
            User(
                email = email,
                password = passwordEncoder.encode(password),
                username = "testUser"
            )
        )
        return jwtUtil.generateAccessToken(user.email)
    }

    @Test
    fun `accessing protected endpoint without access token returns 403`() {
        mockMvc.get("/api/v1/notes/all")
            .andExpect {
                status { isForbidden() }
            }
    }

    @Test
    fun `access with invalid access token returns 401`() {
        mockMvc.get("/api/v1/notes/all") {
            header("Authorization", "Bearer invalid.jwt.token")
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    fun `access with expired access token returns 401`() {
        val expiredToken = Jwts.builder()
            .setSubject(email)
            .setIssuedAt(Date(System.currentTimeMillis() - 10_000))
            .setExpiration((Date(System.currentTimeMillis() - 5_000)))
            .signWith(jwtUtil.getKey())
            .compact()

        mockMvc.get("/api/v1/notes/all") {
            header("Authorization", "Bearer $expiredToken")
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    fun `access protected endpoint with valid access token returns 200`() {
        val validToken = generateValidToken(email,password)

        mockMvc.get("/api/v1/notes/all") {
            header("Authorization","Bearer $validToken")
        }
            .andExpect {
                status { isOk() }
            }
    }
}