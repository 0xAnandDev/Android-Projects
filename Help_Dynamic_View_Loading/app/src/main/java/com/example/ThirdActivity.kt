package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.help_dynamic_view_loading.R
import com.example.logindashboard.MainActivity

class ThirdActivity : AppCompatActivity() {

    private lateinit var batteryLevel: Button
    private lateinit var batteryStatus: Button

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = level * 100 / scale.toFloat()
            batteryLevel.text = "Battery Level: ${batteryPct.toInt()}%"

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            batteryStatus.text = if (isCharging) "Battery Status: Charging" else "Battery Status: Not Charging"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_third)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize battery buttons
        batteryLevel = findViewById(R.id.batteryLevel)
        batteryStatus = findViewById(R.id.batteryStatus)

        // Initialize action buttons with restored IDs
        val workerBtn = findViewById<Button>(R.id.workerBtn)
        val phonebookbutton = findViewById<Button>(R.id.phonebookbutton)
        val contactDetailBtn = findViewById<Button>(R.id.contactDetailBtn)
        val googlebtn = findViewById<Button>(R.id.googlebtn)
        val camerabtn = findViewById<Button>(R.id.camerabtn)
        val dailbutton = findViewById<Button>(R.id.dailbutton)
        val startservicebtn = findViewById<Button>(R.id.startservicebtn)
        val stopservicebtn = findViewById<Button>(R.id.stopservicebtn)
        val logoutbtn = findViewById<Button>(R.id.logoutbtn)

        workerBtn.setOnClickListener {
            Toast.makeText(this, "Background Worker Started", Toast.LENGTH_SHORT).show()
        }

        phonebookbutton.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/"))
            startActivity(intent)
        }

        contactDetailBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/1"))
            startActivity(intent)
        }

        googlebtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com"))
            startActivity(intent)
        }

        camerabtn.setOnClickListener {
            val intent = Intent("android.media.action.IMAGE_CAPTURE")
            startActivity(intent)
        }

        // STARTING AND STOPPING SERVICE VIA BROADCAST
        startservicebtn.setOnClickListener {
            val intent = Intent("com.example.START_SERVICE")
            intent.setPackage(packageName)
            sendBroadcast(intent)
        }

        stopservicebtn.setOnClickListener {
            val intent = Intent("com.example.STOP_SERVICE")
            intent.setPackage(packageName)
            sendBroadcast(intent)
        }

        dailbutton.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1234567890"))
            startActivity(intent)
        }

        logoutbtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(batteryReceiver)
    }
}
