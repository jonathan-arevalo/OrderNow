package com.tuapp.ordernow

import android.app.Application
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.data.local.AppDatabase
import com.tuapp.ordernow.data.seed.SeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OrderNowApp : Application() {
    lateinit var database: AppDatabase
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        container = AppContainer(database)
        CoroutineScope(Dispatchers.IO).launch {
            SeedData.populateIfEmpty(database)
        }
    }
}
