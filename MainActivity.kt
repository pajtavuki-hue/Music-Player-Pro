package com.musicplayerpro.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import org.json.JSONArray

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private val audioPicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val arr = JSONArray()
        uris.forEach { uri ->
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            val name = queryName(uri)
            arr.put(org.json.JSONObject().put("uri", uri.toString()).put("name", name))
        }
        if (::webView.isInitialized) {
            webView.evaluateJavascript("window.onNativeAudioPicked && window.onNativeAudioPicked(${arr});", null)
        }
    }

    private fun queryName(uri: Uri): String {
        var name = "Audio track"
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) name = it.getString(0) ?: name
        }
        return name
    }

    inner class PlayerBridge {
        @JavascriptInterface fun chooseAudio() { runOnUiThread { audioPicker.launch(arrayOf("audio/*")) } }
        @JavascriptInterface fun play(url: String, title: String, artist: String) {
            val i = Intent(this@MainActivity, PlaybackService::class.java).apply {
                action = PlaybackService.ACTION_PLAY
                putExtra(PlaybackService.EXTRA_URL, url)
                putExtra(PlaybackService.EXTRA_TITLE, title)
                putExtra(PlaybackService.EXTRA_ARTIST, artist)
            }
            startForegroundService(i)
        }
        @JavascriptInterface fun pause() = send(PlaybackService.ACTION_PAUSE)
        @JavascriptInterface fun resume() = send(PlaybackService.ACTION_RESUME)
        @JavascriptInterface fun stop() = send(PlaybackService.ACTION_STOP)
        private fun send(action: String) {
            startService(Intent(this@MainActivity, PlaybackService::class.java).setAction(action))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.addJavascriptInterface(PlayerBridge(), "NativePlayer")
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        setContentView(webView)
        if (savedInstanceState == null) webView.loadUrl("file:///android_asset/index.html")
        else webView.restoreState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }
}
