package com.shashanthnetha.radius.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    // 1. Get all messages sorted by time (newest at bottom)
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<Message>>

    // 2. Save a new message
    @Insert
    suspend fun insertMessage(message: Message)
}