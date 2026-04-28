package com.jagadesh.noteKeepingApp.exception

data class InvalidRefreshTokenException(
    override val message: String,
): Exception()
