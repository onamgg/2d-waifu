package com.kyndred.local

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val prefsName = "kyndred_prefs"
    private val keyServerUrl = "server_url"
    private val defaultUrl = "http://192.168.1.100:12393"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1001)
        }

        webView = WebView(this)
        webView.setBackgroundColor(Color.parseColor("#07080d"))
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                runOnUiThread {
                    request?.grant(request.resources)
                }
            }
        }

        setContentView(webView)

        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        val savedUrl = prefs.getString(keyServerUrl, null)
        if (savedUrl.isNullOrBlank()) {
            promptForServerUrl(defaultUrl)
        } else {
            webView.loadUrl(savedUrl)
        }
    }

    private fun promptForServerUrl(initial: String) {
        val input = EditText(this)
        input.setText(initial)
        AlertDialog.Builder(this)
            .setTitle("Kyndred Server URL")
            .setMessage("Enter your 24/7 cloud URL (https://...) or PC LAN URL (http://PC-IP:12393):")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("Connect") { _, _ ->
                val url = input.text.toString().trim().ifEmpty { defaultUrl }
                getSharedPreferences(prefsName, MODE_PRIVATE)
                    .edit()
                    .putString(keyServerUrl, url)
                    .apply()
                webView.loadUrl(url)
            }
            .show()
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
