package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.HtmlSourceScreen
import com.example.ui.PortfolioTab
import com.example.ui.PortfolioUiState
import com.example.ui.PortfolioViewModel
import com.example.ui.PortfolioWebPreview
import com.example.ui.ViewportMode
import com.example.ui.theme.PraveenPortfolioTheme

class MainActivity : ComponentActivity() {
  private val viewModel: PortfolioViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PraveenPortfolioTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        PortfolioStudioApp(
          uiState = uiState,
          onSelectTab = viewModel::selectTab,
          onToggleViewport = viewModel::toggleViewportMode,
          onDismissHint = viewModel::dismissDeployHint,
          onRetry = viewModel::loadWebsiteAsset,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioStudioApp(
  uiState: PortfolioUiState,
  onSelectTab: (PortfolioTab) -> Unit,
  onToggleViewport: () -> Unit,
  onDismissHint: () -> Unit,
  onRetry: () -> Unit,
) {
  val context = LocalContext.current
  var reloadTrigger by remember { mutableIntStateOf(0) }

  val readyState = uiState as? PortfolioUiState.Ready
  BackHandler(enabled = readyState?.selectedTab == PortfolioTab.HTML_SOURCE) {
    onSelectTab(PortfolioTab.LIVE_WEBSITE)
  }

  val saveHtmlLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
      val html = (uiState as? PortfolioUiState.Ready)?.htmlSource ?: return@rememberLauncherForActivityResult
      if (uri != null) {
        runCatching {
          context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(html.toByteArray(Charsets.UTF_8))
          }
        }.onSuccess {
          Toast.makeText(context, "Saved index.html", Toast.LENGTH_SHORT).show()
        }.onFailure {
          Toast.makeText(context, "Failed to save file", Toast.LENGTH_SHORT).show()
        }
      }
    }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        title = {
          Column {
            Text(
              text = "Praveen Kankali",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Portfolio Website (index.html)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        actions = {
          if (readyState != null) {
            if (readyState.selectedTab == PortfolioTab.LIVE_WEBSITE) {
              IconButton(
                onClick = onToggleViewport,
                modifier = Modifier.testTag("viewport_toggle_button"),
              ) {
                Icon(
                  imageVector =
                    if (readyState.viewportMode == ViewportMode.MOBILE) {
                      Icons.Default.DesktopWindows
                    } else {
                      Icons.Default.PhoneAndroid
                    },
                  contentDescription =
                    if (readyState.viewportMode == ViewportMode.MOBILE) {
                      "Switch to desktop viewport"
                    } else {
                      "Switch to mobile viewport"
                    },
                )
              }
              IconButton(
                onClick = { reloadTrigger++ },
                modifier = Modifier.testTag("reload_website_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Reload portfolio website",
                )
              }
            }
            IconButton(
              onClick = { saveHtmlLauncher.launch("index.html") },
              modifier = Modifier.testTag("topbar_save_html_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = stringResource(R.string.export_html_action),
              )
            }
          }
        },
      )
    },
    bottomBar = {
      if (readyState != null) {
        NavigationBar(
          modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          NavigationBarItem(
            selected = readyState.selectedTab == PortfolioTab.LIVE_WEBSITE,
            onClick = { onSelectTab(PortfolioTab.LIVE_WEBSITE) },
            modifier = Modifier.testTag("nav_live_website"),
            icon = {
              Icon(
                imageVector =
                  if (readyState.selectedTab == PortfolioTab.LIVE_WEBSITE) {
                    Icons.Filled.Language
                  } else {
                    Icons.Outlined.Language
                  },
                contentDescription = stringResource(R.string.website_tab_label),
              )
            },
            label = { Text(stringResource(R.string.website_tab_label)) },
          )
          NavigationBarItem(
            selected = readyState.selectedTab == PortfolioTab.HTML_SOURCE,
            onClick = { onSelectTab(PortfolioTab.HTML_SOURCE) },
            modifier = Modifier.testTag("nav_html_source"),
            icon = {
              Icon(
                imageVector =
                  if (readyState.selectedTab == PortfolioTab.HTML_SOURCE) {
                    Icons.Filled.Code
                  } else {
                    Icons.Outlined.Code
                  },
                contentDescription = stringResource(R.string.source_tab_label),
              )
            },
            label = { Text(stringResource(R.string.source_tab_label)) },
          )
        }
      }
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      when (uiState) {
        is PortfolioUiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.testTag("loading_indicator"))
          }
        }
        is PortfolioUiState.Error -> {
          Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = uiState.message,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
            )
            Spacer(modifier = Modifier.size(16.dp))
            Button(onClick = onRetry, modifier = Modifier.testTag("retry_button")) {
              Text("Retry")
            }
          }
        }
        is PortfolioUiState.Ready -> {
          Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = uiState.showDeployHint) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Standalone HTML/CSS/JS site active. Tap HTML Source to copy or save index.html.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                  )
                  IconButton(
                    onClick = onDismissHint,
                    modifier = Modifier.testTag("dismiss_hint_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "Dismiss info banner",
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }
            }

            when (uiState.selectedTab) {
              PortfolioTab.LIVE_WEBSITE -> {
                PortfolioWebPreview(
                  htmlSource = uiState.htmlSource,
                  viewportMode = uiState.viewportMode,
                  reloadTrigger = reloadTrigger,
                  modifier = Modifier.weight(1f),
                )
              }
              PortfolioTab.HTML_SOURCE -> {
                HtmlSourceScreen(
                  htmlSource = uiState.htmlSource,
                  onCopyHtml = { copyToClipboard(context, uiState.htmlSource) },
                  onSaveHtmlFile = { saveHtmlLauncher.launch("index.html") },
                  onShareHtml = { shareHtmlSource(context, uiState.htmlSource) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun copyToClipboard(context: Context, html: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("Praveen Portfolio HTML", html))
  Toast.makeText(context, "HTML copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareHtmlSource(context: Context, html: String) {
  runCatching {
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/html"
        putExtra(Intent.EXTRA_SUBJECT, "Praveen Kankali Portfolio Website (index.html)")
        putExtra(Intent.EXTRA_TEXT, html)
      }
    context.startActivity(Intent.createChooser(sendIntent, "Share index.html"))
  }.onFailure {
    Toast.makeText(context, "Unable to share HTML", Toast.LENGTH_SHORT).show()
  }
}
