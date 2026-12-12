package com.nuansa.rdpautoupload

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var tvUrl: TextView
    private val prefsName = "rdp_prefs"
    private val keyUrl = "dashboard_url"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        tvUrl = findViewById(R.id.tvUrl)
        val btnRefresh: Button = findViewById(R.id.btnRefresh)
        val btnSettings: Button = findViewById(R.id.btnSettings)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        webView.webViewClient = WebViewClient()

        btnRefresh.setOnClickListener {
            webView.reload()
        }

        btnSettings.setOnClickListener {
            showUrlDialog()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })

        val savedUrl = getSavedUrl()
        if (savedUrl.isNullOrBlank()) {
            showUrlDialog()
        } else {
            loadDashboard(savedUrl)
        }
    }

    private fun getSavedUrl(): String? {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        return prefs.getString(keyUrl, null)
    }

    private fun saveUrl(url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) {
            url.trim()
        } else {
            "http://${url.trim()}"
        }
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(keyUrl, normalized)
            .apply()
        loadDashboard(normalized)
    }

    private fun loadDashboard(url: String) {
        tvUrl.text = url
        webView.loadUrl(url)
    }

    private fun showUrlDialog() {
        val input = EditText(this).apply {
            hint = "Contoh: 100.64.0.1:8001"
            setText(getSavedUrl() ?: "")
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(this)
            .setTitle("Alamat Dashboard RDP")
            .setMessage("Masukkan IP & Port RDP untuk HP ini:")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    saveUrl(text)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
