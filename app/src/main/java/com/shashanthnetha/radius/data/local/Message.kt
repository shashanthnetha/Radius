package com.shashanthnetha.radius.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val senderName: String,
    val timestamp: Long,
    val isFromMe: Boolean,
    // New fields for images
    val type: String = "text",
    val imageUri: String? = null
)