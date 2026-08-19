package com.example.logindashboard

import android.app.Service
import android.content.Intent
import android.os.IBinder
import java.util.TimerTask
import java.util.Timer
import android.util.Log

class LoginDashborad_Service : Service() {
    private var timer: Timer? = null
    private var isStarted = false
    private var counter = 0

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (isStarted) {
            Log.d("ServiceLog", "Service already started")
        } else {
            Log.d("ServiceLog", "Service started")
            isStarted = true
            timer = Timer()
            timer?.schedule(object : TimerTask() {
                override fun run() {
                    Log.d("ServiceLog", "$counter th log entry created")
                    counter++
                }
            }, 0, 1000)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        timer = null
        isStarted = false
        Log.d("ServiceLog", "Service destroyed")
    }
}
