package com.pushuptracker

import android.app.Application
import com.pushuptracker.data.local.AppDatabase
import com.pushuptracker.data.local.PreferencesManager
import com.pushuptracker.data.repository.PushUpRepository

class PushUpTrackerApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: PushUpRepository by lazy { PushUpRepository(database) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
}

