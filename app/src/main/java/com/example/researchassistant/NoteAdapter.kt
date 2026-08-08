package com.example.researchassistant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class NoteAdapter(
    private val notes: List<NotesActivity.Note>,
    private val onShare: (NotesActivity.Note) -> Unit,
    private val onDelete: (NotesActivity.Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val content: TextView = view.findViewById(R.id.tvNoteContent)
        val date: TextView = view.findViewById(R.id.tvNoteDate)
        val btnShare: MaterialButton = view.findViewById(R.id.btnShare)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.content.text = note.content
        holder.date.text = note.date
        holder.btnShare.setOnClickListener { onShare(note) }
        holder.btnDelete.setOnClickListener { onDelete(note) }
    }

    override fun getItemCount() = notes.size
}
