package com.example.loceater

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.TableAdapter // ✅ Use the unified Adapter
import com.example.loceater.models.TableModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TableBookingActivity : AppCompatActivity() {

    private lateinit var rvTables: RecyclerView
    private lateinit var layoutBookingBar: LinearLayout
    private lateinit var tvSelectedTable: TextView
    private lateinit var btnConfirm: Button

    private lateinit var adapter: TableAdapter // ✅ Use TableAdapter
    private var tableList = mutableListOf<TableModel>()
    private var selectedTable: TableModel? = null

    // Store Restaurant Data
    private var restaurantId: String = ""
    private var restaurantName: String = ""

    // ✅ Store Date & Time (Defaults to "Now")
    private var bookingDate: String = ""
    private var bookingTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_table_booking)
        supportActionBar?.hide()

        // 1. Get Data from Intent
        restaurantId = intent.getStringExtra("RESTAURANT_ID") ?: ""
        restaurantName = intent.getStringExtra("RESTAURANT_NAME") ?: "Restaurant"

        // If coming from a "Select Date" screen, grab those extra values.
        // Otherwise, default to current time.
        bookingDate = intent.getStringExtra("DATE") ?: getCurrentDate()
        bookingTime = intent.getStringExtra("TIME") ?: getCurrentTime()

        if (restaurantId.isEmpty()) {
            Toast.makeText(this, "Error: Restaurant not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 2. Init Views
        rvTables = findViewById(R.id.rvCustomerTables)
        layoutBookingBar = findViewById(R.id.layoutBookingBar)
        tvSelectedTable = findViewById(R.id.tvSelectedTable)
        btnConfirm = findViewById(R.id.btnConfirmBooking)

        // 3. Setup Grid Layout
        rvTables.layoutManager = GridLayoutManager(this, 2)

        // ✅ 4. Setup Adapter with Click Listener
        adapter = TableAdapter(tableList) { table ->
            onTableSelected(table)
        }
        rvTables.adapter = adapter

        // 5. Fetch Tables (Live Availability)
        loadTables()

        // 6. Confirm Action
        btnConfirm.setOnClickListener {
            if (selectedTable != null) {
                val intent = Intent(this, ReservationDetailsActivity::class.java)

                intent.putExtra("RESTAURANT_ID", restaurantId)
                intent.putExtra("RESTAURANT_NAME", restaurantName)
                intent.putExtra("TABLE_ID", selectedTable!!._id)
                intent.putExtra("TABLE_NUMBER", "Table ${selectedTable!!.tableNumber}")

                // ✅ Pass the selected time so the next screen knows when to book
                intent.putExtra("DATE", bookingDate)
                intent.putExtra("TIME", bookingTime)

                startActivity(intent)
            }
        }
    }

    private fun loadTables() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // ✅ FIX: Send Date & Time to check availability
                val response = RetrofitClient.instance.getTables(restaurantId, bookingDate, bookingTime)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        tableList.clear()
                        tableList.addAll(response.body()!!)
                        adapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this@TableBookingActivity, "No tables found", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun onTableSelected(table: TableModel) {
        // ✅ FIX: Check 'isReserved' (New Field) instead of 'isAvailable'
        if (table.isReserved) {
            Toast.makeText(this, "⚠️ Table busy until ${table.availableTime}", Toast.LENGTH_SHORT).show()
            return
        }

        // Highlight selection
        selectedTable = table
        layoutBookingBar.visibility = View.VISIBLE
        tvSelectedTable.text = "Selected: Table ${table.tableNumber} (${table.seats} Seats)"
    }

    // --- HELPER FUNCTIONS ---
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}