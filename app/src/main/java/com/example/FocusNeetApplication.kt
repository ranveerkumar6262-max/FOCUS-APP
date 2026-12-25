package com.example

import android.app.Application
import com.example.data.FocusDatabase
import com.example.data.FocusRepository
import com.example.data.PreferencesRepository

class FocusNeetApplication : Application() {
    lateinit var repository: FocusRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = FocusDatabase.getInstance(this)
        val prefs = PreferencesRepository(this)
        repository = FocusRepository(database.focusDao(), prefs)
    }
}
