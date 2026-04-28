package com.example.notemakingapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class CachedNote(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val color: Long,
    val createdAt: String,
    val updatedAt: String
)
