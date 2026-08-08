package com.example.researchassistant

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var etSearch: TextInputEditText
    private lateinit var recentContainer: LinearLayout
    private lateinit var tvNoRecent: TextView
    private lateinit var tvResultsLabel: TextView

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
        recentContainer = findViewById(R.id.recentContainer)
        tvNoRecent = findViewById(R.id.tvNoRecent)
        tvResultsLabel = findViewById(R.id.tvResultsLabel)

        val cardNotes = findViewById<MaterialCardView>(R.id.cardNotes)
        val cardHistory = findViewById<MaterialCardView>(R.id.cardHistory)
        val cardBookmarks = findViewById<MaterialCardView>(R.id.cardBookmarks)

        // WebView setup
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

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

        cardNotes.setOnClickListener {
            startActivity(Intent(this, NotesActivity::class.java))
        }

        cardHistory.setOnClickListener {
            Toast.makeText(this, "History coming soon", Toast.LENGTH_SHORT).show()
        }

        cardBookmarks.setOnClickListener {
            Toast.makeText(this, "Bookmarks coming soon", Toast.LENGTH_SHORT).show()
        }

        loadRecentResearch()
    }

    override fun onResume() {
        super.onResume()
        loadRecentResearch()
    }

    private fun performSearch() {
        val query = etSearch.text?.toString()?.trim().orEmpty()
        if (query.isEmpty()) {
            Toast.makeText(this, "Enter a search query", Toast.LENGTH_SHORT).show()
            return
        }

        saveToHistory(query)
        loadRecentResearch()

        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://duckduckgo.com/?q=$encoded"

        tvResultsLabel.visibility = View.VISIBLE
        webView.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun saveToHistory(query: String) {
        val prefs = getSharedPreferences("research_prefs", MODE_PRIVATE)
        val raw = prefs.getString("history_list", "") ?: ""
        val list = if (raw.isBlank()) mutableListOf() else raw.split("|").toMutableList()

        list.remove(query)
        list.add(0, query)

        while (list.size > 15) {
            list.removeAt(list.lastIndex)
        }

        prefs.edit().putString("history_list", list.joinToString("|")).apply()
    }

    private fun loadRecentResearch() {
        recentContainer.removeAllViews()

        val prefs = getSharedPreferences("research_prefs", MODE_PRIVATE)
        val raw = prefs.getString("history_list", "") ?: ""
        val list = if (raw.isBlank()) emptyList() else raw.split("|")

        if (list.isEmpty()) {
            tvNoRecent.visibility = View.VISIBLE
            return
        }

        tvNoRecent.visibility = View.GONE

        list.take(6).forEach { query ->
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(4, 4, 4, 4) }
                radius = 12f * resources.displayMetrics.density
                cardElevation = 1f * resources.displayMetrics.density
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    etSearch.setText(query)
                    performSearch()
                }
            }

            val tv = TextView(this).apply {
                text = query
                setPadding(28, 24, 28, 24)
                textSize = 15f
                setTextColor(resources.getColor(R.color.text_primary, theme))
                maxLines = 1
            }

            card.addView(tv)
            recentContainer.addView(card)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.visibility == View.VISIBLE && webView.canGoBack()) {
            webView.goBack()
        } else if (webView.visibility == View.VISIBLE) {
            webView.visibility = View.GONE
            tvResultsLabel.visibility = View.GONE
        } else {
            super.onBackPressed()
        }
    }
}
