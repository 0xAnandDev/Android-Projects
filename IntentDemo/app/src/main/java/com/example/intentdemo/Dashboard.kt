package com.example.intentdemo

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class Dashboard : AppCompatActivity() {

    private val airplaneModeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
                val isAirplaneModeOn = intent.getBooleanExtra("state", false)
                val statusText = if (isAirplaneModeOn) "Airplane Mode: ON" else "Airplane Mode: OFF"
                
                AlertDialog.Builder(this@Dashboard)
                    .setTitle("Airplane Mode Change")
                    .setMessage(statusText)
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        findViewById<Button>(R.id.btnBatteryInfo).setOnClickListener {
            showDetailedBatteryInfo()
        }

        findViewById<Button>(R.id.Contacts_btn).setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnDialerPad).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnGoogle).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnCamera).setOnClickListener {
            showCameraOptions()
        }

        findViewById<Button>(R.id.btnDownloaderWorker).setOnClickListener {
            startDownloaderWorker()
        }

        findViewById<Button>(R.id.btnStartService).setOnClickListener {
            startService(Intent(this, MyService::class.java))
        }

        findViewById<Button>(R.id.btnStopService).setOnClickListener {
            stopService(Intent(this, MyService::class.java))
        }

        findViewById<Button>(R.id.btnStartMusic).setOnClickListener {
            startService(Intent(this, MusicService::class.java))
        }

        findViewById<Button>(R.id.btnStopMusic).setOnClickListener {
            stopService(Intent(this, MusicService::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showDetailedBatteryInfo() {
        val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = registerReceiver(null, iFilter)

        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = level * 100 / scale.toFloat()

        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val statusStr = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val chargePlug = batteryStatus?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        val plugStr = when (chargePlug) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Charger"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "None (On Battery)"
        }

        val health = batteryStatus?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthStr = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val voltage = batteryStatus?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val temperature = (batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: 0) / 10.0
        val technology = batteryStatus?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Unknown"

        val message = """
            • Battery Level: ${batteryPct.toInt()}%
            • Charging Status: $statusStr
            • Power Source: $plugStr
            • Health: $healthStr
            • Voltage: $voltage mV
            • Temperature: $temperature °C
            • Technology: $technology
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Complete Battery Information")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun startDownloaderWorker() {
        val downloadRequest = PeriodicWorkRequestBuilder<DownloadWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueue(downloadRequest)
        Toast.makeText(this, "15-Min Downloader Worker Started", Toast.LENGTH_SHORT).show()
    }

    private fun showCameraOptions() {
        val options = arrayOf("Take Photo", "Record Video", "GPS Photo")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choose Camera Option")
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
                1 -> startActivity(Intent(MediaStore.ACTION_VIDEO_CAPTURE))
                2 -> {
                    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    intent.putExtra("android.intent.extra.quickCapture", true)
                    startActivity(intent)
                }
            }
        }
        builder.show()
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(airplaneModeReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED))
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(airplaneModeReceiver)
    }
}