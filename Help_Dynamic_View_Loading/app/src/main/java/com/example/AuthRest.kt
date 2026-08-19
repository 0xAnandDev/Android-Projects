package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.help_dynamic_view_loading.R
import com.example.logindashboard.MainActivity

class AuthRest : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_auth_rest)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val okBtn = findViewById<Button>(R.id.okBtn)
        var loginStatus = false

        val username = intent.getStringExtra("username")
        val password = intent.getStringExtra("password")

        val resultveiw = findViewById<TextView>(R.id.resutlView)
        // Allow any non-empty username and password
        if(!username.isNullOrEmpty() && !password.isNullOrEmpty()){
            resultveiw.text = "$username: Login Successfull"
            loginStatus = true
        } else {
            resultveiw.text = "$username: Login Failed"
            loginStatus = false
        }

        okBtn.setOnClickListener {
            if (loginStatus) {
                val intent = Intent(this, ThirdActivity::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
        }
    }
}
