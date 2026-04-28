package com.example.notemakingapp.network

import com.example.notemakingapp.model.AuthResponse
import com.example.notemakingapp.model.LoginRequest
import com.example.notemakingapp.model.NewNoteAdditionRequest
import com.example.notemakingapp.model.Note
import com.example.notemakingapp.model.NoteResponse
import com.example.notemakingapp.model.RefreshTokenRequest
import com.example.notemakingapp.model.RegistrationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegistrationRequest
    ): Response<String>

    @POST("auth/refresh")
    suspend fun getNewAccessToken(
        @Body request: RefreshTokenRequest
    ): Response<AuthResponse>

    @GET("notes/all")
    suspend fun getNotes(
        @Header("Authorization") token: String
    ): Response<List<Note>>

    @POST("notes/add")
    suspend fun createNote(
        @Header("Authorization") token: String,
        @Body note: NewNoteAdditionRequest
    ): Response<Note>

    @PUT("notes/update/{id}")
    suspend fun updateNote(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body note: NewNoteAdditionRequest
    ): Response<Unit>

    @DELETE("notes/remove/{id}")
    suspend fun deleteNote(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Unit>

    @POST("auth/logout")
    suspend fun logout(
        @Body refreshTokenRequest: RefreshTokenRequest
    ): Response<Unit>
}