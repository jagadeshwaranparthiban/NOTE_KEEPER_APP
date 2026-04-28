package com.jagadesh.noteKeepingApp.repository

import com.jagadesh.noteKeepingApp.model.Note
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface NoteRepo: MongoRepository<Note, ObjectId> {
    fun findByIdAndOwnerId(id: ObjectId, ownerId: String): Note?
    fun findAllByOwnerId(ownerId: String): List<Note>
}