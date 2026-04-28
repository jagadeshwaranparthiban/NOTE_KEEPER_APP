package com.jagadesh.noteKeepingApp.controller

import com.jagadesh.noteKeepingApp.dto.NoteRequestDto
import com.jagadesh.noteKeepingApp.dto.NoteResponseDto
import com.jagadesh.noteKeepingApp.dto.NoteInfoDto
import com.jagadesh.noteKeepingApp.dto.SuccessResponse
import com.jagadesh.noteKeepingApp.exception.NoteNotFoundException
import com.jagadesh.noteKeepingApp.service.NoteService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/notes")
class NoteController {

    private var noteService: NoteService

    constructor(noteService: NoteService) {
        this.noteService = noteService
    }

    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    fun saveNote(@Valid @RequestBody body: NoteRequestDto): NoteResponseDto {
        return noteService.addNote(
            body.title,
            body.content,
            body.color,
        )
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    fun getAllNotes(): List<NoteInfoDto> {
        return noteService.getAllNotes() ?: listOf()
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun getNoteByTitle(@PathVariable id: String): NoteInfoDto {
        return noteService.getNoteById(id)
    }

    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun updateNote(@PathVariable id: String, @RequestBody updatedNote: NoteRequestDto): NoteResponseDto {
        return noteService.updateNote(id, updatedNote.title, updatedNote.content, updatedNote.color)
    }

    @DeleteMapping("/remove/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun deleteNote(@PathVariable id: String): SuccessResponse {
        return noteService.deleteNote(id)
    }
}