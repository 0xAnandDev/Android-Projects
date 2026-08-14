package com.example.intentdemo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val uid = findViewById<EditText>(R.id.uid)
        val pwd = findViewById<EditText>(R.id.pwd)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val clearBtn = findViewById<Button>(R.id.clearBtn)

        clearBtn.setOnClickListener {
            uid.setText("")
            pwd.setText("")
        }

        loginBtn.setOnClickListener {
            val username = uid.text.toString()
            val password = pwd.text.toString()

            if (username.isEmpty()) {
                uid.error = "Please enter username"
            } else if (password.isEmpty()) {
                pwd.error = "Please enter password"
            } else if (username == "Anand" && password == "123") {
                // Successful login goes directly to Dashboard
                val intent = Intent(this, Dashboard::class.java)
                startActivity(intent)
            } else {
                // Failed login goes to Result Screen to show error
                val intent = Intent(this, LoginResultScreen::class.java)
                intent.putExtra("username", username)
                intent.putExtra("password", password)
                startActivity(intent)
            }
        }
    }
}