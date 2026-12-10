package com.example.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortfolioWebPreview(
  htmlSource: String,
  viewportMode: ViewportMode,
  reloadTrigger: Int,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var canGoBack by remember { mutableStateOf(false) }

  BackHandler(enabled = canGoBack) { webViewRef?.goBack() }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.apply {
        stopLoading()
        destroy()
      }
      webViewRef = null
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("portfolio_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
          }
          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val url = request?.url ?: return false
                val scheme = url.scheme?.lowercase()
                if (scheme == "http" || scheme == "https" || scheme == "mailto") {
                  openExternalUri(ctx, url)
                  return true
                }
                return false
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                canGoBack = view?.canGoBack() == true
              }
            }
          loadDataWithBaseURL(
            "https://praveenkankali.portfolio/",
            htmlSource,
            "text/html",
            "UTF-8",
            null,
          )
          webViewRef = this
        }
      },
      update = { webView ->
        val isDesktop = viewportMode == ViewportMode.DESKTOP
        webView.settings.useWideViewPort = isDesktop
        webView.settings.loadWithOverviewMode = isDesktop
        webView.settings.userAgentString =
          if (isDesktop) {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
          } else {
            null
          }
        val renderKey = Pair(reloadTrigger, viewportMode)
        if (webView.tag != renderKey) {
          webView.tag = renderKey
          webView.loadDataWithBaseURL(
            "https://praveenkankali.portfolio/",
            htmlSource,
            "text/html",
            "UTF-8",
            null,
          )
        }
      },
    )
  }
}

private fun openExternalUri(context: Context, uri: Uri) {
  runCatching {
    val intent =
      Intent(Intent.ACTION_VIEW, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    context.startActivity(intent)
  }.onFailure {
    Toast.makeText(context, "No app found to open $uri", Toast.LENGTH_SHORT).show()
  }
}
