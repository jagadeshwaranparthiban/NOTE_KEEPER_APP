package com.example.notemakingapp.storage

import android.content.Context
import com.example.notemakingapp.model.CachedNote
import com.example.notemakingapp.model.NoteDao
import com.example.notemakingapp.model.NewNoteAdditionRequest
import com.example.notemakingapp.model.Note
import com.example.notemakingapp.model.RefreshTokenRequest
import com.example.notemakingapp.network.RetrofitClient

class NotesRepository {

    suspend fun getNotes(context: Context): List<Note>? {
        val dao = NoteDatabase.getInstance(context).noteDao()
        val token = TokenManager.getAccessToken(context)

        if (token != null) {
            return try {
                val response = RetrofitClient.apiService.getNotes("Bearer $token")
                android.util.Log.d("HomeDebug", "response code=${response.code()}")
                android.util.Log.d("HomeDebug", "body=${response.body()}")
                android.util.Log.d("HomeDebug", "error=${response.errorBody()?.string()}")
                if (response.isSuccessful) {
                    val notes = response.body() ?: emptyList()
                    android.util.Log.d("HomeDebug", "notes size=${notes.size}")
                    dao.clearAll()
                    dao.insertAll(notes.map { note ->
                        CachedNote(
                            id = note.id,
                            title = note.title,
                            content = note.content,
                            color = note.color,
                            createdAt = note.createdAt,
                            updatedAt = note.updatedAt
                        )
                    })
                    notes
                } else {
                    getCachedNotes(dao)
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeDebug", "Exception: ${e::class.java.simpleName} - ${e.message}")
                getCachedNotes(dao)
            }
        } else {
            android.util.Log.d("HomeDebug", "token is null, loading from cache")
            return getCachedNotes(dao)
        }
    }

    private suspend fun getCachedNotes(dao: NoteDao): List<Note> {
        return dao.getAllNotes().map { cached ->
            Note(
                id = cached.id,
                title = cached.title,
                content = cached.content,
                color = cached.color,
                createdAt = cached.createdAt,
                updatedAt = cached.updatedAt,
                ownerId = null
            )
        }
    }

    suspend fun createNote(context: Context, request: NewNoteAdditionRequest): Boolean {
        val token = TokenManager.getAccessToken(context)
            ?: return false

        return try {
            val response = RetrofitClient.apiService.createNote(
                "Bearer $token",
                request
            )
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateNote(context: Context, id: String, request: NewNoteAdditionRequest): Boolean {
        val token = TokenManager.getAccessToken(context)
            ?: return false
        android.util.Log.d("EditNote", "Calling updateNote with id='$id', token exists=${token.isNotEmpty()}")
        return try {
            val response = RetrofitClient.apiService.updateNote(
                "Bearer $token",
                id,
                request
            )
            android.util.Log.d("EditNote", "Code: ${response.code()}")
            android.util.Log.d("EditNote", "Error: ${response.errorBody()?.string()}")
            response.isSuccessful
        } catch (e: Exception) {
            android.util.Log.e("EditNote", "Exception during updateNote: ${e.message}")
            false
        }
    }

    suspend fun deleteNote(context: Context, id: String): Boolean {
        val token = TokenManager.getAccessToken(context) ?: return false
        return try {
            val response = RetrofitClient.apiService.deleteNote("Bearer $token", id)
            if (response.isSuccessful) {
                NoteDatabase.getInstance(context).noteDao().deleteById(id)
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun logout(context: Context): Boolean {
        val token = TokenManager.getAccessToken(context) ?: return false
        return try {
            val response = RetrofitClient.apiService.logout(RefreshTokenRequest(
                refreshToken = TokenManager.getRefreshToken(context)))
            if (response.isSuccessful) {
                TokenManager.clearTokens(context)
                true
            } else {
                TokenManager.clearTokens(context)
                true
            }
        } catch (e: Exception) {
            TokenManager.clearTokens(context)
            true
        }
    }
}