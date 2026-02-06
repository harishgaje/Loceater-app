package com.example.loceater

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ManagerCreateOfferActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ❌ Removed 'enableEdgeToEdge()' to fix the crash
        setContentView(R.layout.activity_manager_create_offer)

        // 1. Initialize Views
        val etTitle = findViewById<TextInputEditText>(R.id.etOfferTitle)
        val etDesc = findViewById<TextInputEditText>(R.id.etOfferDesc)
        val etTag = findViewById<TextInputEditText>(R.id.etOfferTag)
        val btnPublish = findViewById<MaterialButton>(R.id.btnPublishOffer)

        // 2. Handle Publish Button Click
        btnPublish.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val tag = etTag.text.toString().trim()

            if (validateInput(title, desc, tag)) {
                publishOffer(title, desc, tag)
            }
        }
    }

    private fun validateInput(title: String, desc: String, tag: String): Boolean {
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter an Offer Title", Toast.LENGTH_SHORT).show()
            return false
        }
        if (desc.isEmpty()) {
            Toast.makeText(this, "Please enter a Description", Toast.LENGTH_SHORT).show()
            return false
        }
        if (tag.isEmpty()) {
            Toast.makeText(this, "Please enter a Tag (e.g. PROMO)", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun publishOffer(title: String, desc: String, tag: String) {
        // TODO: Send data to Backend API (We can implement this later)

        // For now, Simulate Success
        Toast.makeText(this, "📢 Offer Broadcasted to nearby users!", Toast.LENGTH_LONG).show()

        // Close screen and go back to Dashboard
        finish()
    }
}