package com.fantom.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fantom.app.data.FantomDatabase
import com.fantom.app.data.Friend
import com.fantom.app.data.Message
import com.fantom.app.data.MessageType
import com.fantom.app.data.SeedData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConversationSummary(
    val friend: Friend,
    val lastMessage: Message?,
    val unreadSnaps: Int,
    val unreadTexts: Int
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = FantomDatabase.get(app).dao()

    private val _snapsSent = MutableStateFlow(0)
    val snapsSent: StateFlow<Int> = _snapsSent

    var pendingSnapPath: String? = null

    val friends: StateFlow<List<Friend>> = dao.friends()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allMessages: StateFlow<List<Message>> = dao.messages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            dao.deleteExpired(System.currentTimeMillis())
            if (dao.friendCount() == 0) {
                dao.insertFriends(SeedData.friends())
                dao.insertMessages(SeedData.messages(System.currentTimeMillis()))
            }
        }
    }

    fun conversationSummaries(friends: List<Friend>, messages: List<Message>): List<ConversationSummary> =
        friends.map { friend ->
            val msgs = messages.filter { it.friendId == friend.id }
            ConversationSummary(
                friend = friend,
                lastMessage = msgs.maxByOrNull { it.sentAt },
                unreadSnaps = msgs.count { !it.fromMe && !it.viewed && it.type == MessageType.SNAP },
                unreadTexts = msgs.count { !it.fromMe && !it.viewed && it.type == MessageType.TEXT }
            )
        }.sortedByDescending { it.lastMessage?.sentAt ?: 0L }

    fun messagesFor(friendId: Long) = dao.messagesFor(friendId)

    fun sendText(friendId: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.insertMessage(
                Message(
                    friendId = friendId,
                    fromMe = true,
                    type = MessageType.TEXT,
                    text = text.trim(),
                    sentAt = now,
                    expiresAt = now + 24 * 60 * 60 * 1000L
                )
            )
        }
    }

    fun sendSnap(friendIds: List<Long>, mediaPath: String) {
        if (friendIds.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.insertMessages(
                friendIds.map { id ->
                    Message(
                        friendId = id,
                        fromMe = true,
                        type = MessageType.SNAP,
                        mediaPath = mediaPath,
                        sentAt = now,
                        expiresAt = now + 24 * 60 * 60 * 1000L
                    )
                }
            )
            _snapsSent.value += friendIds.size
        }
    }

    fun openSnap(message: Message) {
        viewModelScope.launch {
            dao.updateMessage(message.copy(viewed = true))
        }
    }
}
