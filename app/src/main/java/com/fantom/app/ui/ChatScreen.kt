package com.fantom.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantom.app.ConversationSummary
import com.fantom.app.MainViewModel
import com.fantom.app.data.MessageType
import com.fantom.app.ui.theme.BubbleOut
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val avatarColors = listOf(
    Color(0xFF7C4DFF), Color(0xFF00BFA5), Color(0xFFFF7043),
    Color(0xFF29B6F6), Color(0xFF66BB6A), Color(0xFFEC407A)
)

@Composable
fun FriendAvatar(friend: com.fantom.app.data.Friend, size: Int = 52) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(avatarColors[friend.colorIndex % avatarColors.size], CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(friend.emoji, fontSize = (size * 0.45).sp)
    }
}

@Composable
fun ChatScreen(
    viewModel: MainViewModel,
    onOpenConversation: (Long) -> Unit
) {
    val friends by viewModel.friends.collectAsState()
    val messages by viewModel.allMessages.collectAsState()
    val summaries = viewModel.conversationSummaries(friends, messages)

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Discussions", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("👻", fontSize = 24.sp)
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(summaries, key = { it.friend.id }) { summary ->
                ConversationRow(summary, onClick = { onOpenConversation(summary.friend.id) })
            }
        }
    }
}

@Composable
private fun ConversationRow(summary: ConversationSummary, onClick: () -> Unit) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FriendAvatar(summary.friend)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(summary.friend.name, color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            val last = summary.lastMessage
            Text(
                text = when {
                    last == null -> "Nouvelle discussion"
                    last.type == MessageType.SNAP && !last.viewed && !last.fromMe ->
                        "Snap reçu — appuie pour ouvrir"
                    last.type == MessageType.SNAP && !last.fromMe -> "Snap ouvert"
                    last.type == MessageType.SNAP -> "Snap envoyé ✓"
                    else -> last.text
                },
                color = if ((summary.unreadSnaps + summary.unreadTexts) > 0) Color.White else Color(0xFF8A8A8A),
                fontSize = 13.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            summary.lastMessage?.let {
                Text(
                    timeFormat.format(Date(it.sentAt)),
                    color = Color(0xFF8A8A8A),
                    fontSize = 11.sp
                )
            }
            if (summary.unreadSnaps > 0) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(BubbleOut, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${summary.unreadSnaps}", color = Color.White, fontSize = 11.sp)
                }
            } else if (summary.unreadTexts > 0) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Color(0xFF3DDC84), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${summary.unreadTexts}", color = Color.Black, fontSize = 11.sp)
                }
            }
        }
    }
}
