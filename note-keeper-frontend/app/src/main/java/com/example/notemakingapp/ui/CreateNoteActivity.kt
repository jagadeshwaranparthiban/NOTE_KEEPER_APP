package com.example.notemakingapp.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.notemakingapp.R
import com.example.notemakingapp.model.NewNoteAdditionRequest
import com.example.notemakingapp.storage.NotesRepository
import kotlinx.coroutines.launch

class CreateNoteActivity : AppCompatActivity() {

    private val repository = NotesRepository()
    private lateinit var noteTitle: EditText
    private lateinit var noteContent: EditText
    private var noteColor: Long = Color.WHITE.toLong()
    private lateinit var btnSaveNote: Button
    private lateinit var noteRequest: NewNoteAdditionRequest
    private var selectedColorView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_note)

        noteTitle = findViewById(R.id.titleInput)
        noteContent = findViewById(R.id.contentInput)
        btnSaveNote = findViewById(R.id.saveButton)

        setupColorPicker()

        btnSaveNote.setOnClickListener {
            createNote()
        }
    }

    private fun setupColorPicker() {
        val colorViews = listOf(
            findViewById<View>(R.id.color1),
            findViewById<View>(R.id.color2),
            findViewById<View>(R.id.color3),
            findViewById<View>(R.id.color4),
            findViewById<View>(R.id.color5),
            findViewById<View>(R.id.color6)
        )

        colorViews.forEach { view ->
            view.setOnClickListener {
                selectedColorView?.foreground = null

                it.foreground = ContextCompat.getDrawable(this, R.drawable.selected_color_border)
                selectedColorView = it
                noteColor = (view.background as android.graphics.drawable.ColorDrawable).color.toLong()
            }
        }
    }

    private fun createNote() {
        val title = noteTitle.text.toString().trim()
        val content = noteContent.text.toString().trim()
        if (title.isEmpty()) {
            noteTitle.error = "Title is required"
            noteTitle.requestFocus()
            return
        }
        if (content.isEmpty()) {
            noteContent.error = "Content is required"
            noteContent.requestFocus()
            return
        }
        noteRequest = NewNoteAdditionRequest(title, content, noteColor)

        lifecycleScope.launch {
            val success = repository.createNote(this@CreateNoteActivity, noteRequest)
            if (success) {
                Toast.makeText(this@CreateNoteActivity, "Note saved", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@CreateNoteActivity, "Failed to save note", Toast.LENGTH_SHORT).show()
            }
        }
    }
}