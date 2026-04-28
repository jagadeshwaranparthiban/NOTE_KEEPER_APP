package com.jagadesh.noteKeepingApp.repository

import com.jagadesh.noteKeepingApp.model.User
import org.springframework.data.mongodb.repository.MongoRepository

interface UserRepo: MongoRepository<User, String> {
    fun findByUsername(username: String): User
    fun findByEmail(email: String): User?
}