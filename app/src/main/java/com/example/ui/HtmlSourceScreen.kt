package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MonoFontFamily

@Composable
fun HtmlSourceScreen(
  htmlSource: String,
  onCopyHtml: () -> Unit,
  onSaveHtmlFile: () -> Unit,
  onShareHtml: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var copiedRecently by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxSize().padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(modifier = Modifier.widthIn(max = 820.dp).fillMaxSize()) {
      Card(
        colors =
          CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Code,
              contentDescription = "HTML file icon",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Standalone index.html",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "This single-file HTML/CSS/JS portfolio works offline or live on GitHub Pages (kankalipraveen483-debug.github.io), Netlify, or Vercel.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onSaveHtmlFile,
              modifier = Modifier.weight(1f).testTag("save_html_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Save HTML file",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(stringResource(R.string.export_html_action))
            }
            FilledTonalButton(
              onClick = {
                onCopyHtml()
                copiedRecently = true
              },
              modifier = Modifier.weight(1f).testTag("copy_html_button"),
            ) {
              Icon(
                imageVector =
                  if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                contentDescription = "Copy HTML code",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                if (copiedRecently) "Copied" else stringResource(R.string.copy_html_action)
              )
            }
            OutlinedButton(
              onClick = onShareHtml,
              modifier = Modifier.testTag("share_html_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = stringResource(R.string.share_html_action),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      val vScroll = rememberScrollState()
      val hScroll = rememberScrollState()
      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
              1.dp,
              MaterialTheme.colorScheme.outline,
              RoundedCornerShape(14.dp),
            )
            .verticalScroll(vScroll)
            .horizontalScroll(hScroll)
            .padding(14.dp)
            .testTag("html_source_viewer"),
      ) {
        SelectionContainer {
          Text(
            text = htmlSource,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
