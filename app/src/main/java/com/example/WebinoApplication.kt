package com.example

import android.app.Application
import android.util.Log
import com.example.data.crypto.SigningManager
import com.example.data.local.db.WebinoDatabase
import com.example.data.local.prefs.UserPreferencesDataStore
import com.example.data.network.WebsiteInspector
import com.example.data.repository.WebinoRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WebinoApplication : Application() {

    // هندلر برای جلوگیری از کرش برنامه در صورت بروز خطا در پس‌زمینه
    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("WebinoApplication", "Caught exception in background scope", throwable)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    val database: WebinoDatabase by lazy { WebinoDatabase.getInstance(this) }
    val preferencesDataStore: UserPreferencesDataStore by lazy { UserPreferencesDataStore(this) }
    val signingManager: SigningManager by lazy { SigningManager(this) }
    val websiteInspector: WebsiteInspector by lazy { WebsiteInspector() }
    val repository: WebinoRepository by lazy {
        WebinoRepository(
            context = this,
            db = database,
            prefsStore = preferencesDataStore,
            signingManager = signingManager,
            websiteInspector = websiteInspector,
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            // استفاده از runCatching برای جلوگیری از بسته شدن برنامه در صورت خطای سیستم‌عامل
            runCatching {
                repository.initializeDefaults()
            }.onFailure { Log.e("WebinoApplication", "initDefaults failed", it) }

            runCatching {
                repository.recoverInterruptedBuilds()
            }.onFailure { Log.e("WebinoApplication", "recoverBuilds failed", it) }

            runCatching {
                com.example.buildengine.BuildStorageManager.cleanupOrphanedWorkDirs(this@WebinoApplication)
            }.onFailure { Log.e("WebinoApplication", "cleanupDirs failed", it) }
        }
    }
}