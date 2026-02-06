package com.example.loceater

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvFullName = findViewById<TextView>(R.id.tvFullName)
        val tvInitials = findViewById<TextView>(R.id.tvProfileInitials)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)

        // Load User Data
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val name = prefs.getString("USER_NAME", "User")

        tvFullName.text = name
        tvInitials.text = name?.take(2)?.uppercase()

        // Logout Logic
        btnLogout.setOnClickListener {
            prefs.edit().clear().apply() // Clear Token

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}