package com.evansatrio.evcharging

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback

/**
 * Single-activity host for the EV Charging Calculator. The entire UI is
 * implemented as HTML / CSS / JS in `assets/index.html`; this Activity
 * exists only to mount a WebView that loads it.
 *
 * Three integration points connect the web layer back to the platform:
 *  1. localStorage (DOM storage) is enabled so the saved-car garage
 *     persists between sessions.
 *  2. mailto: links from the About screen are intercepted in
 *     shouldOverrideUrlLoading and dispatched to the system mail app.
 *  3. The system Back button is delegated to a JS function called
 *     `handleAndroidBack`. The web app navigates within itself when
 *     possible and returns false to let the activity finish when the
 *     user is at the home screen.
 */
class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            setBackgroundColor(0xFF19193D.toInt())

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme ?: return false
                    if (scheme == "mailto" || scheme == "tel") {
                        return try {
                            startActivity(Intent(Intent.ACTION_SENDTO, uri))
                            true
                        } catch (_: ActivityNotFoundException) {
                            true
                        }
                    }
                    return false
                }
            }

            loadUrl("file:///android_asset/index.html")
        }
        setContentView(webView)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript(
                    "(typeof handleAndroidBack === 'function') ? handleAndroidBack() : false"
                ) { result ->
                    if (result != "true") finish()
                }
            }
        })
    }
}
