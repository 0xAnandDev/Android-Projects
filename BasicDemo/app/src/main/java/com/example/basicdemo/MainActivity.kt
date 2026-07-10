package com.example.basicdemo

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val num1 = findViewById<EditText>(R.id.editTextNumber2)
        val num2 = findViewById<EditText>(R.id.editTextNumber3)
        val result = findViewById<EditText>(R.id.editTextText2)

        findViewById<Button>(R.id.button7).setOnClickListener { calculate(num1, num2, result, "+") }
        findViewById<Button>(R.id.button8).setOnClickListener { calculate(num1, num2, result, "-") }
        findViewById<Button>(R.id.button9).setOnClickListener { calculate(num1, num2, result, "*") }
        findViewById<Button>(R.id.button10).setOnClickListener { calculate(num1, num2, result, "/") }
    }

    private fun calculate(n1: EditText, n2: EditText, res: EditText, op: String) {
        val s1 = n1.text.toString()
        val s2 = n2.text.toString()

        if (s1.isEmpty() || s2.isEmpty()) {
            Toast.makeText(this, "Please enter both numbers", Toast.LENGTH_SHORT).show()
            return
        }

        val d1 = s1.toDoubleOrNull() ?: 0.0
        val d2 = s2.toDoubleOrNull() ?: 0.0
        var total = 0.0

        when (op) {
            "+" -> total = d1 + d2
            "-" -> total = d1 - d2
            "*" -> total = d1 * d2
            "/" -> {
                if (d2 == 0.0) {
                    Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show()
                    return
                }
                total = d1 / d2
            }
        }
        res.setText(total.toString())
    }
}
