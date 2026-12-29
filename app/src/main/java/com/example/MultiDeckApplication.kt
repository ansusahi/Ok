package com.example

import android.app.Application
import com.example.data.local.MultiDeckDatabase
import com.example.data.repository.MultiDeckRepository
import com.example.data.repository.SettingsRepository

class AppContainer(application: Application) {
    private val database: MultiDeckDatabase = MultiDeckDatabase.getInstance(application)
    val settingsRepository: SettingsRepository = SettingsRepository(application)
    val repository: MultiDeckRepository = MultiDeckRepository(
        context = application,
        profileDao = database.profileDao(),
        codeDao = database.codeDao(),
        monitorDao = database.monitorDao()
    )
}

class MultiDeckApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
