package com.shashanthnetha.radius

import android.app.Application
import androidx.room.Room
import com.shashanthnetha.radius.data.local.AppDatabase

class RadiusApplication : Application() {
    // We use 'lazy' so the database is only created when we first need it.
    // This speeds up the app startup time.
    val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "radius_db" // The name of the file inside the phone
        ).build()
    }
}