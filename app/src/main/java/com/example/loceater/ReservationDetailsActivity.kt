package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loceater.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class ReservationDetailsActivity : AppCompatActivity() {

    private lateinit var etDate: TextInputEditText
    private lateinit var etTime: TextInputEditText
    private lateinit var etGuests: TextInputEditText
    private lateinit var btnSend: MaterialButton

    private var finalDate = ""
    private var finalTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservation_details)
        supportActionBar?.hide()

        val restaurantId = intent.getStringExtra("RESTAURANT_ID") ?: ""
        val tableId = intent.getStringExtra("TABLE_ID") ?: ""
        val restName = intent.getStringExtra("RESTAURANT_NAME") ?: "Restaurant"
        val tableNum = intent.getStringExtra("TABLE_NUMBER") ?: ""

        val tvRestName = findViewById<TextView>(R.id.tvRestNameHeader)
        val tvTableNum = findViewById<TextView>(R.id.tvTableNumberHeader)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etGuests = findViewById(R.id.etGuestCount)
        btnSend = findViewById(R.id.btnSendRequest)

        tvRestName.text = restName
        tvTableNum.text = tableNum

        // Date Picker
        etDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Booking Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                finalDate = sdf.format(selection)
                etDate.setText(finalDate)
            }
            datePicker.show(supportFragmentManager, "DATE")
        }

        // Time Picker
        etTime.setOnClickListener {
            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(19)
                .setMinute(0)
                .setTitleText("Select Time")
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val hour = timePicker.hour
                val min = timePicker.minute

                // Format for Server (HH:MM)
                finalTime = String.format(Locale.getDefault(), "%02d:%02d", hour, min)

                // Format for Display (07:00 PM)
                val amPm = if (hour < 12) "AM" else "PM"
                val displayHour = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
                etTime.setText(String.format("%02d:%02d %s", displayHour, min, amPm))
            }
            timePicker.show(supportFragmentManager, "TIME")
        }

        // Send Button
        btnSend.setOnClickListener {
            val guestsStr = etGuests.text.toString()

            if (finalDate.isEmpty() || finalTime.isEmpty() || guestsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ FIX: Convert String to Int safely
            val guestsInt = guestsStr.toIntOrNull() ?: 2

            sendBooking(restaurantId, tableId, guestsInt)
        }
    }

    private fun sendBooking(restId: String, tableId: String, guests: Int) {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", null)

        if (userId == null) {
            Toast.makeText(this, "Please Login First", Toast.LENGTH_LONG).show()
            return
        }

        // 🛠️ DEBUG: Check logs to ensure data is correct
        Log.d("BOOKING", "Sending -> User: $userId, Rest: $restId, Table: $tableId, Date: $finalDate, Guests: $guests")

        val params = HashMap<String, Any>()
        params["userId"] = userId
        params["restaurantId"] = restId
        params["tableId"] = tableId
        params["date"] = finalDate
        params["time"] = finalTime
        params["guests"] = guests     // Sending Integer
        params["status"] = "Pending"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.bookTable(params)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ReservationDetailsActivity, "Request Sent Successfully! ✅", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        // 🔍 READ ERROR BODY: This tells you WHY it failed (e.g. "Missing guests field")
                        val errorMsg = response.errorBody()?.string() ?: "Unknown Error"
                        Toast.makeText(this@ReservationDetailsActivity, "Failed: $errorMsg", Toast.LENGTH_LONG).show()
                        Log.e("BOOKING_ERROR", "Code: ${response.code()} Body: $errorMsg")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ReservationDetailsActivity, "Network Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}