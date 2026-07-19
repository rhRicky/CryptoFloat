package com.cryptof.ricky.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cryptof.ricky.service.ForegroundService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("BootReceiver", "Boot completed, starting service")
        context?.let { ForegroundService.start(it) }
    }
}
