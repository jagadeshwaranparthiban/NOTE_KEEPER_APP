package com.jagadesh.noteKeepingApp.exception

data class UserNotFoundException(
    override val message: String
): Exception()
