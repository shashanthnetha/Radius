package com.shashanthnetha.radius.data

data class Device(
    val endpointId: String, // The unique ID from Google
    val name: String,       // The nickname (e.g., "Netha")
    val isConnected: Boolean = true
)