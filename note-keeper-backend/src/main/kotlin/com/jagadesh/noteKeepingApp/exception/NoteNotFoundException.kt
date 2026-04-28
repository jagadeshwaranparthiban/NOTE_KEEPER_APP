package com.jagadesh.noteKeepingApp.exception

data class NoteNotFoundException(
    override val message: String
) : Exception()
