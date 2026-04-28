package com.jagadesh.noteKeepingApp.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class NoteRequestDto(
    @field:NotBlank
    val title: String,
    val content: String,

    @field:NotNull
    val color: Long
)
