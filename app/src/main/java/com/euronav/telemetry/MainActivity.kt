package com.euronav.telemetry

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.json.JSONObject

/**
 * Native Android Companion Activity for EuroNav Telemetry.
 * - Keeps screen awake for in-cab truck dashboard mounting
 * - Runs native OkHttp LAN WebSocket client (bypasses browser mixed-content ws:// restrictions)
 * - Streams live telemetry frames directly into the GPS Navigator & Route Planner UI
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var socketClient: TelemetrySocketClient

    // Replace with your deployed EuroNav web URL or bundle dist/ into app/src/main/assets/www/
    private val companionUrl: String = "file:///android_asset/www/index.html"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep phone/tablet screen awake while driving
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableImmersiveCabMode()

        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.parseColor("#090D16"))
        setContentView(webView)

        socketClient = TelemetrySocketClient(
            onFrame = { jsonFrame ->
                runOnUiThread {
                    val escaped = JSONObject.quote(jsonFrame)
                    webView.evaluateJavascript(
                        "window.__EURONAV_NATIVE_FRAME__ && window.__EURONAV_NATIVE_FRAME__($escaped);",
                        null
                    )
                }
            },
            onStatusChanged = { status ->
                runOnUiThread {
                    val escaped = JSONObject.quote(status)
                    webView.evaluateJavascript(
                        "window.__EURONAV_NATIVE_STATUS__ && window.__EURONAV_NATIVE_STATUS__($escaped);",
                        null
                    )
                }
            },
            onError = { errorMsg ->
                runOnUiThread {
                    val escaped = JSONObject.quote(errorMsg)
                    webView.evaluateJavascript(
                        "window.__EURONAV_NATIVE_ERROR__ && window.__EURONAV_NATIVE_ERROR__($escaped);",
                        null
                    )
                }
            }
        )

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            allowFileAccess = true
            allowContentAccess = true
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = true
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = true
            mediaPlaybackRequiresUserGesture = false
        }

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(NativeLanBridge(), "EuroNavAndroid")
        webView.loadUrl(companionUrl)
    }

    private fun enableImmersiveCabMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    inner class NativeLanBridge {
        @JavascriptInterface
        fun connectLan(wsUrl: String) {
            socketClient.connect(wsUrl)
        }

        @JavascriptInterface
        fun disconnectLan() {
            socketClient.disconnect()
        }
    }

    override fun onDestroy() {
        socketClient.disconnect()
        webView.destroy()
        super.onDestroy()
    }
}
