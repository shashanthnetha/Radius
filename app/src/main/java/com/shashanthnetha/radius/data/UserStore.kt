package com.shashanthnetha.radius.data

import android.content.Context

class UserStore(context: Context) {
    // We use SharedPreferences, the standard Android way to save small settings
    private val prefs = context.getSharedPreferences("radius_prefs", Context.MODE_PRIVATE)

    // Save the name
    fun saveUsername(name: String) {
        prefs.edit().putString("username", name).apply()
    }

    // Get the name (returns null if not set yet)
    fun getUsername(): String? {
        return prefs.getString("username", null)
    }
}