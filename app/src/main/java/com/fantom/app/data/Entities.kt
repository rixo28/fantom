package com.fantom.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey val id: Long,
    val name: String,
    val emoji: String,
    val colorIndex: Int,
    val latitude: Double,
    val longitude: Double
)

enum class MessageType { TEXT, SNAP }

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val friendId: Long,
    val fromMe: Boolean,
    val type: MessageType,
    val text: String = "",
    val mediaPath: String? = null,
    val sentAt: Long,
    val expiresAt: Long,
    val viewed: Boolean = false
)
