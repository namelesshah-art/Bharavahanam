package com.example

import android.app.Application
import com.example.ai.BharavahanamAiService
import com.example.data.AppDatabase
import com.example.data.TransportRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ApnaTransportApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: TransportRepository
        private set

    val aiService: BharavahanamAiService by lazy {
        BharavahanamAiService()
    }

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getInstance(this)
        repository = TransportRepository(
            vehicleDao = database.vehicleDao(),
            driverDao = database.driverDao(),
            bookingDao = database.bookingDao(),
            settingsDao = database.appSettingsDao()
        )
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
