package com.example.intentdemo

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class FragmentActivity : AppCompatActivity() {

    private var currentCount = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fragment)

        val btnAdd = findViewById<Button>(R.id.btnAddFragment)
        val btnBack = findViewById<Button>(R.id.btnBackToDashboard)

        // Show "null" or initial state if desired, or start with 1
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DynamicFragment())
            .commit()

        btnAdd.setOnClickListener {
            val fragment = DynamicFragment.newInstance(currentCount)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
            currentCount++
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}