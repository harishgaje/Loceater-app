package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddTableActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_table)

        val etNumber = findViewById<EditText>(R.id.etTableNumber)
        val etSeats = findViewById<EditText>(R.id.etSeats)
        val etSpeciality = findViewById<EditText>(R.id.etSpeciality)
        val etImage = findViewById<EditText>(R.id.etImageUrl)
        val btnSave = findViewById<Button>(R.id.btnSaveTable)

        btnSave.setOnClickListener {
            val number = etNumber.text.toString()
            val seats = etSeats.text.toString()
            val speciality = etSpeciality.text.toString()
            val image = etImage.text.toString()

            if (number.isNotEmpty() && seats.isNotEmpty()) {
                saveTable(number, seats.toInt(), speciality, image)
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveTable(number: String, seats: Int, speciality: String, image: String) {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", "")

        val params = HashMap<String, Any>()
        params["managerId"] = managerId!!
        params["tableNumber"] = number
        params["seats"] = seats
        params["speciality"] = speciality
        params["imageUrl"] = image
        params["isAvailable"] = true // Default to Active

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.addTable(params)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@AddTableActivity, "Table Added Successfully!", Toast.LENGTH_SHORT).show()
                        finish() // Go back to list
                    } else {
                        Toast.makeText(this@AddTableActivity, "Failed to add", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}