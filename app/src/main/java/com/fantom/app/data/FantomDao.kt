package com.fantom.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FantomDao {

    @Query("SELECT * FROM friends ORDER BY name")
    fun friends(): Flow<List<Friend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriends(friends: List<Friend>)

    @Query("SELECT * FROM messages ORDER BY sentAt ASC")
    fun messages(): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE friendId = :friendId ORDER BY sentAt ASC")
    fun messagesFor(friendId: Long): Flow<List<Message>>

    @Insert
    suspend fun insertMessage(message: Message): Long

    @Insert
    suspend fun insertMessages(messages: List<Message>)

    @Update
    suspend fun updateMessage(message: Message)

    @Query("SELECT COUNT(*) FROM friends")
    suspend fun friendCount(): Int

    @Query("SELECT * FROM friends WHERE id = :id")
    suspend fun friendById(id: Long): Friend?

    @Query("DELETE FROM messages WHERE expiresAt < :now")
    suspend fun deleteExpired(now: Long)
}
