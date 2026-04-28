package com.jagadesh.noteKeepingApp.exception

data class InvalidUserException(
    override val message: String
): Exception()
