package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.data.local.EnGuardiaDatabase
import com.example.data.repository.OnboardingPreferencesRepository
import com.example.data.repository.ScanHistoryRepository

class EnGuardiaContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: EnGuardiaDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            EnGuardiaDatabase::class.java,
            "enguardia_offline.db"
        ).build()
    }

    val historyRepository: ScanHistoryRepository by lazy {
        ScanHistoryRepository(database.scanHistoryDao())
    }

    val onboardingRepository: OnboardingPreferencesRepository by lazy {
        OnboardingPreferencesRepository(appContext)
    }

    companion object {
        @Volatile
        private var instance: EnGuardiaContainer? = null

        fun get(context: Context): EnGuardiaContainer {
            return instance ?: synchronized(this) {
                instance ?: EnGuardiaContainer(context).also { instance = it }
            }
        }
    }
}
