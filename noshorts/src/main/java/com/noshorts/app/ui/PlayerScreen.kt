package com.noshorts.app.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.noshorts.app.MainViewModel
import com.noshorts.app.ui.theme.NoShortsRed
import com.noshorts.app.ui.theme.TextDim

/**
 * Écran lecteur : vidéo horizontale classique (embed YouTube), titre, chaîne
 * et suggestions. AUCUN lecteur vertical, AUCUN swipe vertical — le seul
 * « défilement » est la liste de suggestions, comme pour des vidéos normales.
 */
@Composable
fun PlayerScreen(viewModel: MainViewModel) {
    val state = viewModel.state.value
    val video = state.selectedVideo ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        PlayerWebView(videoId = video.id, modifier = Modifier.fillMaxWidth())

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = video.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 23.sp
            )
            Text(
                text = video.channel,
                color = TextDim,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Text(
            text = "Suggestions",
            color = TextDim,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (state.suggestionsLoading) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NoShortsRed)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.suggestions, key = { it.id }) { suggestion ->
                    VideoCard(
                        video = suggestion,
                        compact = true,
                        onClick = { viewModel.openVideo(suggestion) }
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PlayerWebView(videoId: String, modifier: Modifier = Modifier) {

    AndroidView(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                webViewClient = WebViewClient()
                loadDataWithBaseURL(
                    "https://www.youtube-nocookie.com",
                    embedHtml(videoId),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        update = { webView ->
            // Ne recharge la vidéo QUE si l'identifiant change (évite de redémarrer
            // la lecture à chaque recomposition, ex. quand les suggestions arrivent).
            if (webView.tag != videoId) {
                webView.tag = videoId
                webView.loadDataWithBaseURL(
                    "https://www.youtube-nocookie.com",
                    embedHtml(videoId),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
        }
    )
}

private fun embedHtml(videoId: String): String = """
    <!DOCTYPE html>
    <html><head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
    <style>
      html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}
      iframe{position:absolute;inset:0;width:100%;height:100%;border:0}
    </style>
    </head><body>
    <iframe src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&rel=0&playsinline=1"
      allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
      allowfullscreen></iframe>
    </body></html>
""".trimIndent()
