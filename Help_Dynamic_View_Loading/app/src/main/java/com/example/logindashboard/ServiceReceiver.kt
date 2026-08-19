package com.example.logindashboard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class ServiceReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("ServiceReceiver", "Received action: $action")

        when (action) {
            "com.example.START_SERVICE" -> {
                val serviceIntent = Intent(context, LoginDashborad_Service::class.java)
                context.startService(serviceIntent)
                Toast.makeText(context, "Service started via Broadcast", Toast.LENGTH_SHORT).show()
            }
            "com.example.STOP_SERVICE" -> {
                val serviceIntent = Intent(context, LoginDashborad_Service::class.java)
                context.stopService(serviceIntent)
                Toast.makeText(context, "Service stopped via Broadcast", Toast.LENGTH_SHORT).show()
            }
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                val isAirplaneModeEnabled = intent.getBooleanExtra("state", false)
                Toast.makeText(context, "Airplane Mode Enabled: $isAirplaneModeEnabled", Toast.LENGTH_LONG).show()
            }
        }
    }
}
