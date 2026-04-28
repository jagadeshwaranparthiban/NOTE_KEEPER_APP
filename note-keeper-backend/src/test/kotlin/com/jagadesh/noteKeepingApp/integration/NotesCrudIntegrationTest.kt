package com.jagadesh.noteKeepingApp.integration

import com.jagadesh.noteKeepingApp.dto.NoteRequestDto
import com.jagadesh.noteKeepingApp.model.Note
import com.jagadesh.noteKeepingApp.model.User
import com.jagadesh.noteKeepingApp.repository.NoteRepo
import com.jagadesh.noteKeepingApp.repository.UserRepo
import com.jagadesh.noteKeepingApp.util.JwtUtil
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.bson.types.ObjectId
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
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant
import kotlin.test.Test

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class NotesCrudIntegrationTest {

    val email1: String = "test@mail.com"
    val password1: String = "password123"
    val email2: String = "test2@mail.com"
    val password2: String = "password12345"

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var userRepo: UserRepo

    @Autowired
    lateinit var noteRepo: NoteRepo

    @Autowired
    lateinit var passwordEncoder: PasswordEncoder

    @Autowired
    lateinit var jwtUtil: JwtUtil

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
        noteRepo.deleteAll()
        userRepo.deleteAll()
    }

    private fun createUserAndToken(testEmail: String, rawPassword: String): String {
        userRepo.save(
            User(
                email = testEmail,
                password = passwordEncoder.encode(rawPassword),
                username = testEmail.substringBefore("@")
            )
        )
        return jwtUtil.generateAccessToken(testEmail).get("accessToken") as String
    }

    @Test
    fun `authenticated user can create note`() {
        val validAccessToken = createUserAndToken(email1, password1)

        val requestJson = """
            {
                "title":"test note",
                "content":"content for test note",
                "color":123
            }
        """.trimIndent()

        mockMvc.post("/api/v1/notes/add") {
            header("Authorization", "Bearer $validAccessToken")
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isCreated() }
        }

        val notes = noteRepo.findAll()
        assertEquals(1, notes.size)
        assertEquals(userRepo.findByEmail(email1)?.id?.toHexString() ?: "owner", notes.first().ownerId)
    }

    @Test
    fun `create note without token returns 401`() {
        mockMvc.post("/api/v1/notes/add") {
            contentType = MediaType.APPLICATION_JSON
            content = "{}"
        }.andExpect {
            status { isForbidden() }
        }
    }

    @Test
    fun `authenticated user can get all his notes`() {
        val token1 = createUserAndToken(email1,password1);
        val token2 = createUserAndToken(email2,password2);

        val ownerId1 = userRepo.findByEmail(email1)?.id?.toHexString() ?: "ownerId"
        val ownerId2 = userRepo.findByEmail(email2)?.id?.toHexString() ?: "ownerId"
        noteRepo.save(
            Note(
                title = "test note 1",
                content = "test note 1 content",
                color = 123,
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
                ownerId = ownerId1
            )
        )

        noteRepo.save(
            Note(
                title = "test note 2",
                content = "test note 2 content",
                color = 456,
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
                ownerId = ownerId2
            )
        )

        mockMvc.get("/api/v1/notes/all") {
            header("Authorization","Bearer $token1")
        }
            .andExpect {
                status { isOk() }
                jsonPath("$.length()").value(1)
                jsonPath("$[0].ownerId").value(ownerId1)
            }
    }

    @Test
    fun `user cannot access another user's note returns 403`() {
        val token1 = createUserAndToken(email1,password1);
        val token2 = createUserAndToken(email2,password2);

        val ownerId1 = userRepo.findByEmail(email1)?.id?.toHexString() ?: "ownerId"
        val ownerId2 = userRepo.findByEmail(email2)?.id?.toHexString() ?: "ownerId"
        val note = noteRepo.save(
            Note(
                title = "test note 2",
                content = "test note 2 content",
                color = 123,
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
                ownerId = ownerId2
            )
        )

        mockMvc.get("/api/v1/notes/${note.id.toHexString()}") {
            header("Authorization","Bearer $token1")
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `user can update own note`() {
        val token = createUserAndToken(email1,password1)
        val ownerId = userRepo.findByEmail(email1)?.id?.toHexString() ?: "ownerId"

        val note = noteRepo.save(
            Note(
                title = "Mine",
                content = "my note",
                color = 123,
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
                ownerId = ownerId
            )
        )

        val newTitle = "Mine updated"
        val newContent = "My note updated"
        val newColor = 456

        val requestJson = """
            {
                "title":"$newTitle",
                "content":"$newContent",
                "color":"$newColor"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/notes/update/${note.id.toHexString()}") {
            header("Authorization","Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isOk() }
        }

        val newUpdatedNote = noteRepo.findById(note.id.toHexString() as ObjectId?).get()

        assertEquals(newUpdatedNote.title, newTitle)
        assertEquals(newUpdatedNote.content, newContent)
        assertEquals(newUpdatedNote.color, newColor)
    }

    @Test
    fun `user can delete own note`() {
        val token = createUserAndToken(email1,password1)
        val ownerId = userRepo.findByEmail(email1)?.id?.toHexString() ?: "owner"

        val note = noteRepo.save(
            Note(
                title = "Mine",
                content = "note to be deleted",
                color = 123,
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
                ownerId = ownerId
            )
        )

        mockMvc.delete("/api/v1/notes/remove/${note.id.toHexString()}") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
        }

        assertTrue(noteRepo.findById(note.id.toHexString() as ObjectId?).isEmpty)
    }

}