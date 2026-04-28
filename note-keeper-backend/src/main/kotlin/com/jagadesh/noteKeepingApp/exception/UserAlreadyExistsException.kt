package com.jagadesh.noteKeepingApp.exception

data class UserAlreadyExistsException(
    override val message: String
): Exception()
