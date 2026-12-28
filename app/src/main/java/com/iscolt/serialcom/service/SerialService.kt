package com.iscolt.serialcom.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder

class SerialService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context): Boolean = runCatching {
            // Linux tty sessions are owned by the app process; do not start a connectedDevice FGS.
            context.startService(Intent(context, SerialService::class.java))
            true
        }.getOrDefault(false)

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, SerialService::class.java)) }
        }
    }
}
