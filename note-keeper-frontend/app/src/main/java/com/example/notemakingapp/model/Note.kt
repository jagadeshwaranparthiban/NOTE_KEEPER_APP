package com.example.notemakingapp.model

import java.time.Instant

data class Note(
    val id: String,
    val ownerId: String?,
    val title: String,
    val content: String,
    val color: Long,
    val createdAt: String,
    val updatedAt: String
)
