package com.jagadesh.noteKeepingApp.service

import com.jagadesh.noteKeepingApp.dto.NoteResponseDto
import com.jagadesh.noteKeepingApp.dto.NoteInfoDto
import com.jagadesh.noteKeepingApp.dto.SuccessResponse
import com.jagadesh.noteKeepingApp.exception.NoteNotFoundException
import com.jagadesh.noteKeepingApp.model.Note
import com.jagadesh.noteKeepingApp.repository.NoteRepo
import com.jagadesh.noteKeepingApp.repository.UserRepo
import org.bson.types.ObjectId
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class NoteService {

    private var noteRepo: NoteRepo
    private var userRepo: UserRepo

    constructor(noteRepo: NoteRepo, userRepo: UserRepo) {
        this.noteRepo = noteRepo
        this.userRepo = userRepo
    }

    fun addNote(title: String, content: String, color: Long): NoteResponseDto {
        val ownerId = userRepo.findByEmail(
            SecurityContextHolder.getContext().authentication.name
        )?.id?.toHexString() ?: "guest"

        val newNote: Note = Note(
            ownerId = ownerId,
            title = title,
            content = content,
            color = color,
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )
        noteRepo.save(newNote)
        return NoteResponseDto(newNote.id.toHexString(),title, content, color, newNote.createdAt, newNote.updatedAt)
    }

    fun getAllNotes(): List<NoteInfoDto> {
        val userEmail = SecurityContextHolder.getContext().authentication.name
        val ownerId: String = userRepo.findByEmail(userEmail)?.id?.toHexString() ?: "guest"

        val notes: List<Note> = noteRepo.findAllByOwnerId(ownerId)
        val noteInfo: List<NoteInfoDto> = notes.map {
            note -> NoteInfoDto(
                id = note.id.toHexString(),
                title = note.title,
                content = note.content,
                color = note.color,
                createdAt = note.createdAt,
                updatedAt = note.updatedAt
            )
        }
        return noteInfo
    }

    fun getNoteById(id: String): NoteInfoDto {
        val ownerId = userRepo.findByEmail(
            SecurityContextHolder.getContext().authentication.name
        )?.id?.toHexString() ?: "owner"

        val note: Note = noteRepo.findByIdAndOwnerId(ObjectId(id), ownerId)
            ?: throw NoteNotFoundException("note $id not found for the user")

        val noteInfo: NoteInfoDto = note.let {
            n -> NoteInfoDto(
                id = n.id.toHexString(),
                title = n.title,
                content = n.content,
                color = n.color,
                createdAt = n.createdAt,
                updatedAt = n.updatedAt
            )
        }
        return noteInfo
    }

    fun updateNote(id: String, title: String, content: String, color: Long): NoteResponseDto {
        val email = SecurityContextHolder.getContext().authentication.name
        val user = userRepo.findByEmail(email)
        val ownerId = user?.id?.toHexString() ?: "guest"

        val allNotes = noteRepo.findAllByOwnerId(ownerId)
        println("DEBUG: total notes for owner=${allNotes.size}")
        allNotes.forEach { println("DEBUG: note id=${it.id.toHexString()}, ownerId=${it.ownerId}") }

        val existingNote: Note = noteRepo.findByIdAndOwnerId(ObjectId(id), ownerId)
            ?: throw NoteNotFoundException("note $id not found for this user")

        val updatedNote: Note = existingNote.copy(
            title = title,
            content = content,
            color = color,
            updatedAt = Instant.now()
        )
        noteRepo.save(updatedNote)

        return NoteResponseDto(
            updatedNote.id.toHexString(),
            updatedNote.title,
            updatedNote.content,
            updatedNote.color,
            updatedNote.createdAt,
            updatedNote.updatedAt
        )
    }

    fun deleteNote(id: String): SuccessResponse {
        val ownerId = userRepo.findByEmail(
            SecurityContextHolder.getContext().authentication.name
        )?.id?.toHexString() ?: "ownerId"

        val note: Note = noteRepo.findByIdAndOwnerId(ObjectId(id), ownerId)
            ?: throw NoteNotFoundException("note $id not found for this user")

        noteRepo.delete(note)
        return SuccessResponse("note: $id deleted successfully.")
    }
}