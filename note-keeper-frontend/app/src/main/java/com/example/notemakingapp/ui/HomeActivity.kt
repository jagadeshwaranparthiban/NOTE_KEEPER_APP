package com.example.notemakingapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.notemakingapp.R
import com.example.notemakingapp.storage.NotesRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class HomeActivity: AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val repository = NotesRepository()
    private lateinit var addNoteButton: FloatingActionButton
    private lateinit var logoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        recyclerView = findViewById(R.id.notesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchNotes()

        addNoteButton = findViewById(R.id.addNoteButton)
        addNoteButton.setOnClickListener {
            val intent = Intent(this@HomeActivity, CreateNoteActivity::class.java)
            startActivity(intent)
        }

        logoutButton = findViewById(R.id.logoutButton)
        logoutButton.setOnClickListener {
            lifecycleScope.launch {
                repository.logout(this@HomeActivity)
                val intent = Intent(this@HomeActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    private fun fetchNotes() {
        lifecycleScope.launch {
            val notes = repository.getNotes(this@HomeActivity)

            if (notes != null) {
                recyclerView.adapter = NoteAdapter(notes.toMutableList()) {  // Updated
                    fetchNotes()
                }
            } else {
                Toast.makeText(
                    this@HomeActivity,
                    "Failed to load notes",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchNotes()
    }
}