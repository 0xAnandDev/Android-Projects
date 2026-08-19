package com.example.logindashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.AuthRest
import com.example.help_dynamic_view_loading.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val clearBtn = findViewById<Button>(R.id.clearBtn)
        val uid = findViewById<EditText>(R.id.uid)
        val pwd = findViewById<EditText>(R.id.pwd)

        //ONCLICK LISTENER FOR LOGIN BUTTON
        loginBtn.setOnClickListener {
            val username = uid.text.toString()
            val password = pwd.text.toString()
            if (username == "") {
                uid.error = "Please enter Username"
            } else if (password == "") {
                pwd.error = "Please enter Password"
            } else {
                val intent = Intent(this, AuthRest::class.java)
                intent.putExtra("username", username)
                intent.putExtra("password", password)
                startActivity(intent)
            }
        }

        //ONCLICK LISTENER FOR CLEAR BUTTON
        clearBtn.setOnClickListener {
            uid.setText("")
            pwd.setText("")
        }
    }
}
