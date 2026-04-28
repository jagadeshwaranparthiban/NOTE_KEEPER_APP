package com.example.notemakingapp.model

data class NewNoteAdditionRequest(
    val title: String,
    val content: String,
    val color: Long
)
