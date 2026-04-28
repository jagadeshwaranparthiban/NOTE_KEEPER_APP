package com.example.notemakingapp.ui

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.notemakingapp.R
import com.example.notemakingapp.model.Note
import com.example.notemakingapp.storage.NotesRepository
import kotlinx.coroutines.launch

class NoteAdapter(private val notes: List<Note>, private val onNoteDeleted: () -> Unit) :
    RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: LinearLayout = view.findViewById(R.id.noteContainer)
        val title: TextView = view.findViewById(R.id.noteTitle)
        val content: TextView = view.findViewById(R.id.noteContent)
        val timestamp: TextView = view.findViewById(R.id.noteTimestamp)
        val edit: ImageView = view.findViewById(R.id.editIcon)
        val delete: ImageView = view.findViewById(R.id.deleteIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun getItemCount(): Int = notes.size

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.title.text = note.title
        holder.content.text = note.content
        holder.timestamp.text = note.createdAt

        holder.edit.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditNoteActivity::class.java)

            intent.putExtra("id", note.id)
            intent.putExtra("title", note.title)
            intent.putExtra("content", note.content)
            intent.putExtra("color", note.color)

            context.startActivity(intent)
        }
        holder.delete.setOnClickListener {
            val context = holder.itemView.context
            AlertDialog.Builder(context)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Yes") { dialog, _ ->
                    dialog.dismiss()
                    (context as AppCompatActivity).lifecycleScope.launch {
                        val repository = NotesRepository()
                        val success = repository.deleteNote(context, note.id)
                        if (success) {
                            Toast.makeText(context, "Note deleted successfully", Toast.LENGTH_SHORT).show()
                            onNoteDeleted()
                        } else {
                            Toast.makeText(context, "Failed to delete note", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
                .show()
        }
        try {
            holder.container.setBackgroundColor(note.color.toInt())
        } catch (e: Exception) {
            holder.container.setBackgroundColor(0xFFFFFFFF.toInt()) // fallback white
        }
    }

}