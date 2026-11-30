package com.fantom.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fantom.app.MainViewModel
import com.fantom.app.data.MessageType
import com.fantom.app.ui.theme.FantomYellow
import java.io.File
import kotlinx.coroutines.delay

@Composable
fun SnapViewerScreen(
    viewModel: MainViewModel,
    messageId: Long,
    onClose: () -> Unit
) {
    val messages by viewModel.allMessages.collectAsState()
    val message = messages.firstOrNull { it.id == messageId }
    var secondsLeft by remember { mutableIntStateOf(5) }

    LaunchedEffect(message?.id) {
        message?.let { viewModel.openSnap(it) }
    }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1_000)
            secondsLeft -= 1
        }
        onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onClose() }
    ) {
        val path = message?.mediaPath
        if (message?.type == MessageType.SNAP && path != null && File(path).exists()) {
            AsyncImage(
                model = File(path),
                contentDescription = "Snap",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(
                color = FantomYellow,
                modifier = Modifier.align(Alignment.Center).size(48.dp)
            )
            Text(
                "Snap indisponible ou déjà ouvert",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(top = 80.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xAA000000), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("${secondsLeft.coerceAtLeast(0)}", color = FantomYellow, fontSize = 18.sp)
            }
        }
    }
}
