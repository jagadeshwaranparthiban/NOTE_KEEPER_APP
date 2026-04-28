package com.jagadesh.noteKeepingApp.repository

import com.jagadesh.noteKeepingApp.model.RefreshToken
import org.springframework.data.mongodb.repository.MongoRepository

interface RefreshTokenRepo : MongoRepository<RefreshToken, String> {
    fun findByToken(token: String): RefreshToken?
    fun deleteByUserEmail(userEmail: String)
}