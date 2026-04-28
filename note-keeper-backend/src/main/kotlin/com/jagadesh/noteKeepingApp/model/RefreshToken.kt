package com.jagadesh.noteKeepingApp.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "refresh_tokens")
data class RefreshToken(
    @Id val id: ObjectId = ObjectId.get(),
    val userEmail: String,
    val token: String,
    val expiresIn: Instant
)
