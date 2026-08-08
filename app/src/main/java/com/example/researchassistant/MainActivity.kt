package com.example.researchassistant

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var etSearch: TextInputEditText

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        etSearch = findViewById(R.id.etSearch)
        val btnSearch = findViewById<MaterialButton>(R.id.btnSearch)
        webView = findViewById(R.id.webView)
        val btnNotes = findViewById<FloatingActionButton>(R.id.btnNotes)

        // WebView setup – privacy friendly
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        // Load DuckDuckGo homepage by default
        webView.loadUrl("https://duckduckgo.com/")

        btnSearch.setOnClickListener { performSearch() }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }

        btnNotes.setOnClickListener {
            startActivity(Intent(this, NotesActivity::class.java))
        }
    }

    private fun performSearch() {
        val query = etSearch.text?.toString()?.trim().orEmpty()
        if (query.isEmpty()) {
            Toast.makeText(this, "Enter a search query", Toast.LENGTH_SHORT).show()
            return
        }

        // Save to simple history
        saveToHistory(query)

        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://duckduckgo.com/?q=$encoded"
        webView.loadUrl(url)
    }

    private fun saveToHistory(query: String) {
        val prefs = getSharedPreferences("research_prefs", MODE_PRIVATE)
        val history = prefs.getStringSet("history", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        history.add(query)
        // Keep only last 20
        if (history.size > 20) {
            history.remove(history.first())
        }
        prefs.edit().putStringSet("history", history).apply()
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
