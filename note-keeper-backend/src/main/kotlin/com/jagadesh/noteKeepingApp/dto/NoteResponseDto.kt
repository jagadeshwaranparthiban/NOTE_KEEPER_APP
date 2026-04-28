package com.jagadesh.noteKeepingApp.dto

import java.time.Instant

data class NoteResponseDto(
    val id: String,
    val title: String,
    val content: String,
    val color: Long,
    val createdAt: Instant,
    val updatedAt: Instant
)
