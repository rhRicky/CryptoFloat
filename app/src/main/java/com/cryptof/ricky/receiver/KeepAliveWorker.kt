package com.cryptof.ricky.receiver

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters

class KeepAliveWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        Log.d("KeepAliveWorker", "Heartbeat - ensuring service is running")
        com.cryptof.ricky.service.ForegroundService.start(applicationContext)
        return Result.success()
    }
}
