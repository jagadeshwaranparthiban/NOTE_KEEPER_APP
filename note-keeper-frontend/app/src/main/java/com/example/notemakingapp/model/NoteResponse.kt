package com.example.notemakingapp.model

data class NoteResponse(
    val id: String,
    val ownerId: String,
    val title: String,
    val content: String,
    val color: Long,
    val createdAt: String,
    val updatedAt: String
)
