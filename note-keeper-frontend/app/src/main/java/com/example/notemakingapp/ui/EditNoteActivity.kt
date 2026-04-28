package com.example.notemakingapp.ui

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

class EditNoteActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var contentInput: EditText
    private lateinit var saveButton: Button
    private var noteId: String = ""
    private var selectedColor: Long = 0L
    private val repository = NotesRepository()
    private var selectedColorView: View? = null  // Added

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_note)

        titleInput = findViewById(R.id.titleInput)
        contentInput = findViewById(R.id.contentInput)
        saveButton = findViewById(R.id.saveButton)

        noteId = intent.getStringExtra("id") ?: ""
        android.util.Log.d("EditNote", "Received noteId='$noteId'")

        selectedColor = intent.getLongExtra("color", 0xFFFFFFFF)

        titleInput.setText(intent.getStringExtra("title") ?: "")
        contentInput.setText(intent.getStringExtra("content") ?: "")

        setupColorPicker()  // Added

        saveButton.setOnClickListener {
            val updatedTitle = titleInput.text.toString().trim()
            val updatedContent = contentInput.text.toString().trim()

            if (updatedTitle.isEmpty()) {
                titleInput.error = "Title cannot be empty"
                return@setOnClickListener
            }

            val request = NewNoteAdditionRequest(
                title = updatedTitle,
                content = updatedContent,
                color = selectedColor
            )

            android.util.Log.d("EditNote", "noteId=$noteId")
            android.util.Log.d("EditNote", "title=$updatedTitle")
            android.util.Log.d("EditNote", "content=$updatedContent")
            android.util.Log.d("EditNote", "color=$selectedColor")
            android.util.Log.d("EditNote", "request=$request")

            lifecycleScope.launch {
                val success = repository.updateNote(this@EditNoteActivity, noteId, request)
                if (success) {
                    Toast.makeText(
                        this@EditNoteActivity,
                        "Note updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@EditNoteActivity,
                        "Failed to update note",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Added
    private fun setupColorPicker() {
        val colorViews = listOf(
            findViewById<View>(R.id.color1),
            findViewById<View>(R.id.color2),
            findViewById<View>(R.id.color3),
            findViewById<View>(R.id.color4),
            findViewById<View>(R.id.color5),
            findViewById<View>(R.id.color6)
        )

        // Highlight the color that matches the note's existing color on load
        colorViews.forEach { view ->
            val viewColor = (view.background as android.graphics.drawable.ColorDrawable).color
            if (viewColor == selectedColor.toInt()) {
                view.foreground = ContextCompat.getDrawable(this, R.drawable.selected_color_border)
                selectedColorView = view
            }
        }

        colorViews.forEach { view ->
            view.setOnClickListener {
                selectedColorView?.foreground = null
                it.foreground = ContextCompat.getDrawable(this, R.drawable.selected_color_border)
                selectedColorView = it
                selectedColor = (view.background as android.graphics.drawable.ColorDrawable).color.toLong()
            }
        }
    }
}