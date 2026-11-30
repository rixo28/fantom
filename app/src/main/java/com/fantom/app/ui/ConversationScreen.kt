package com.fantom.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fantom.app.MainViewModel
import com.fantom.app.data.Message
import com.fantom.app.data.MessageType
import com.fantom.app.ui.theme.BubbleIn
import com.fantom.app.ui.theme.BubbleOut
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConversationScreen(
    viewModel: MainViewModel,
    friendId: Long,
    onBack: () -> Unit,
    onOpenSnapViewer: (Long) -> Unit
) {
    val friends by viewModel.friends.collectAsState()
    val messages by viewModel.messagesFor(friendId).collectAsState(initial = emptyList())
    var input by remember { mutableStateOf("") }
    val friend = friends.firstOrNull { it.id == friendId }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
            }
            friend?.let {
                FriendAvatar(it, size = 36)
                Text(
                    it.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    onOpenSnap = { onOpenSnapViewer(it.id) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Envoyer un message…", color = Color(0xFF8A8A8A)) },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = com.fantom.app.ui.theme.FantomYellow,
                    focusedBorderColor = Color(0xFF3A3A3A),
                    unfocusedBorderColor = Color(0xFF2A2A2A)
                ),
                maxLines = 4
            )
            IconButton(onClick = {
                viewModel.sendText(friendId, input)
                input = ""
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Envoyer",
                    tint = com.fantom.app.ui.theme.FantomYellow
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: Message,
    onOpenSnap: (Message) -> Unit
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start
    ) {
        when {
            message.type == MessageType.SNAP && !message.fromMe && !message.viewed -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .clickable { onOpenSnap(message) }
                        .background(BubbleOut, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text("📷 Snap — appuie pour ouvrir", color = Color.White)
                }
            }
            message.type == MessageType.SNAP && !message.fromMe -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(BubbleIn, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text("Snap ouvert ✓", color = Color(0xFF8A8A8A))
                }
            }
            message.type == MessageType.SNAP && message.fromMe -> {
                Column {
                    if (message.mediaPath != null && File(message.mediaPath).exists()) {
                        AsyncImage(
                            model = File(message.mediaPath),
                            contentDescription = "Snap envoyé",
                            modifier = Modifier
                                .widthIn(max = 220.dp)
                                .background(BubbleIn, RoundedCornerShape(18.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .background(BubbleIn, RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Text("Snap envoyé ✓", color = Color(0xFF8A8A8A))
                        }
                    }
                    Text(
                        timeFormat.format(Date(message.sentAt)),
                        color = Color(0xFF6E6E6E),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            else -> {
                Column(horizontalAlignment = if (message.fromMe) Alignment.End else Alignment.Start) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .background(
                                if (message.fromMe) BubbleOut else BubbleIn,
                                RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(message.text, color = Color.White)
                    }
                    Text(
                        timeFormat.format(Date(message.sentAt)),
                        color = Color(0xFF6E6E6E),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
