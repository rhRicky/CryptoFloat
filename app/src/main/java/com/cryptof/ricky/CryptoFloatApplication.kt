package com.cryptof.ricky

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.cryptof.ricky.service.ForegroundService

class CryptoFloatApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val intent = Intent(this, ForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, intent)
        } else {
            startService(intent)
        }
    }
}
