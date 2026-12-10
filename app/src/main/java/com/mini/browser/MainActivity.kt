package com.mini.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.webkit.*
import android.widget.EditText
import android.widget.ProgressBar

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var url: EditText
    private lateinit var bar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.web)
        url = findViewById(R.id.url)
        bar = findViewById(R.id.bar)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            builtInZoomControls = true
            displayZoomControls = false
        }

        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(v: WebView, u: String, f: android.graphics.Bitmap?) {
                bar.visibility = View.VISIBLE
                if (!url.hasFocus()) url.setText(u)
            }
            override fun onPageFinished(v: WebView, u: String) {
                bar.visibility = View.GONE
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(v: WebView, p: Int) { bar.progress = p }
        }
        web.setDownloadListener { dl, ua, cd, mime, _ ->
            val req = DownloadManager.Request(Uri.parse(dl))
                .setMimeType(mime)
                .addRequestHeader("User-Agent", ua)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(dl, cd, mime))
            (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
        }

        url.setOnEditorActionListener { _, _, _ ->
            load(url.text.toString())
            url.clearFocus()
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(url.windowToken, 0)
            true
        }

        load(intent?.data?.toString() ?: "https://duckduckgo.com")
    }

    private fun load(input: String) {
        val q = input.trim()
        if (q.isEmpty()) return
        val target = when {
            q.startsWith("http://") || q.startsWith("https://") -> q
            q.contains(".") && !q.contains(" ") -> "https://$q"
            else -> "https://duckduckgo.com/?q=" + Uri.encode(q)
        }
        web.loadUrl(target)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
