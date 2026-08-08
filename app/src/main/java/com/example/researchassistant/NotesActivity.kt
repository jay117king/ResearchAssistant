package com.example.researchassistant

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class NotesActivity : AppCompatActivity() {

    private lateinit var etNote: TextInputEditText
    private lateinit var rvNotes: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: NoteAdapter
    private val notes = mutableListOf<Note>()

    data class Note(val id: Long, val content: String, val date: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Research Notes"

        etNote = findViewById(R.id.etNote)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveNote)
        rvNotes = findViewById(R.id.rvNotes)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = NoteAdapter(notes,
            onShare = { note -> shareNote(note) },
            onDelete = { note -> deleteNote(note) }
        )

        rvNotes.layoutManager = LinearLayoutManager(this)
        rvNotes.adapter = adapter

        loadNotes()

        btnSave.setOnClickListener { saveNote() }
    }

    private fun saveNote() {
        val content = etNote.text?.toString()?.trim().orEmpty()
        if (content.isEmpty()) {
            Toast.makeText(this, "Note is empty", Toast.LENGTH_SHORT).show()
            return
        }

        val date = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())
        val note = Note(System.currentTimeMillis(), content, date)
        notes.add(0, note)
        saveToPrefs()
        adapter.notifyItemInserted(0)
        etNote.text?.clear()
        updateEmptyState()
        Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
    }

    private fun deleteNote(note: Note) {
        val index = notes.indexOf(note)
        if (index >= 0) {
            notes.removeAt(index)
            adapter.notifyItemRemoved(index)
            saveToPrefs()
            updateEmptyState()
        }
    }

    private fun shareNote(note: Note) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${note.content}\n\n— Research Assistant")
        }
        startActivity(Intent.createChooser(intent, "Share note"))
    }

    private fun loadNotes() {
        val prefs = getSharedPreferences("research_prefs", MODE_PRIVATE)
        val json = prefs.getString("notes", "[]") ?: "[]"
        try {
            val array = JSONArray(json)
            notes.clear()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                notes.add(Note(
                    obj.getLong("id"),
                    obj.getString("content"),
                    obj.getString("date")
                ))
            }
            adapter.notifyDataSetChanged()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        updateEmptyState()
    }

    private fun saveToPrefs() {
        val array = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject()
            obj.put("id", note.id)
            obj.put("content", note.content)
            obj.put("date", note.date)
            array.put(obj)
        }
        getSharedPreferences("research_prefs", MODE_PRIVATE)
            .edit()
            .putString("notes", array.toString())
            .apply()
    }

    private fun updateEmptyState() {
        tvEmpty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        rvNotes.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
