package com.example

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#111111")),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#111111")),
    )
    setContent {
      MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        Scaffold(
          modifier = Modifier.fillMaxSize().background(Color(0xFF111111)),
          containerColor = Color(0xFF111111),
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          FilitoWebHost(modifier = Modifier.fillMaxSize().padding(innerPadding))
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FilitoWebHost(modifier: Modifier = Modifier) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  BackHandler(enabled = true) {
    val webView = webViewRef
    if (webView != null) {
      webView.evaluateJavascript("window.__filitoHandleBack && window.__filitoHandleBack()") { result ->
        if (result != "true") {
          if (webView.canGoBack()) {
            webView.goBack()
          }
        }
      }
    }
  }

  Box(modifier = modifier.background(Color(0xFF111111)).testTag("filito_webview_container")) {
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("filito_webview"),
      factory = { context ->
        WebView(context).apply {
          setBackgroundColor(AndroidColor.parseColor("#111111"))
          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            useWideViewPort = true
            loadWithOverviewMode = true
            mediaPlaybackRequiresUserGesture = false
          }
          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val url = request?.url?.toString().orEmpty()
                return !url.startsWith("file:///android_asset/")
              }
            }
          loadUrl("file:///android_asset/index.html")
          webViewRef = this
        }
      },
      update = { webViewRef = it },
    )
  }
}
