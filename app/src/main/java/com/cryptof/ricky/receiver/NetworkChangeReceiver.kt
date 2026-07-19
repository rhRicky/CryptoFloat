package com.cryptof.ricky.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cryptof.ricky.service.ForegroundService

class NetworkChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("NetworkChangeReceiver", "Network changed, checking service")
        context?.let { ForegroundService.start(it) }
    }
}
