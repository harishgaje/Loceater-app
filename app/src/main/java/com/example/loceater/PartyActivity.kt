package com.example.loceater

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class PartyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_party)

        val etOccasion = findViewById<TextInputEditText>(R.id.etOccasion)
        val etGuests = findViewById<TextInputEditText>(R.id.etGuests)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmitParty)

        btnSubmit.setOnClickListener {
            val occasion = etOccasion.text.toString()
            val guests = etGuests.text.toString()

            if (occasion.isNotEmpty() && guests.isNotEmpty()) {
                // Simulate sending request
                Toast.makeText(this, "Inquiry Sent! We will call you shortly.", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Please fill in the details", Toast.LENGTH_SHORT).show()
            }
        }
    }
}