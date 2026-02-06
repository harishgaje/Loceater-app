package com.example.loceater

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.TableAdapter
import com.example.loceater.models.TableModel
import com.example.loceater.network.RetrofitClient
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManageTablesActivity : AppCompatActivity() {

    private lateinit var rvTables: RecyclerView
    private lateinit var fabAdd: ExtendedFloatingActionButton
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: TableAdapter
    private var tableList = mutableListOf<TableModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_tables)
        supportActionBar?.hide()

        // 1. Initialize Views
        rvTables = findViewById(R.id.rvTables)
        fabAdd = findViewById(R.id.fabAddTable)
        layoutEmpty = findViewById(R.id.layoutEmptyState)

        // 2. Setup RecyclerView
        rvTables.layoutManager = GridLayoutManager(this, 2)

        // ✅ FIX 1: Provide the 'onClick' listener required by the new TableAdapter
        adapter = TableAdapter(tableList) { table ->
            // Manager Action: Show details or "Edit" (Future Feature)
            val status = if (table.isReserved) "Reserved until ${table.availableTime}" else "Available"
            Toast.makeText(this, "Table ${table.tableNumber}: $status", Toast.LENGTH_SHORT).show()
        }
        rvTables.adapter = adapter

        // 3. Setup Navigation
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddTableActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadRestaurantAndTables()
    }

    private fun loadRestaurantAndTables() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", null)

        if (managerId == null) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val rResponse = RetrofitClient.instance.getRestaurantByManager(managerId)

                withContext(Dispatchers.Main) {
                    if (rResponse.isSuccessful && rResponse.body() != null) {
                        val data = rResponse.body()!!

                        if (data.exists && data.restaurantId != null) {
                            fetchTables(data.restaurantId!!)
                        } else {
                            Toast.makeText(this@ManageTablesActivity, "Restaurant not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ManageTablesActivity, "Sync Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchTables(restId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // ✅ FIX 2: Pass Current Date & Time to see LIVE STATUS
                // The API now expects (restId, date, time).
                val today = getCurrentDate()
                val now = getCurrentTime()

                val response = RetrofitClient.instance.getTables(restId, today, now)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        tableList.clear()
                        tableList.addAll(response.body()!!)
                        adapter.notifyDataSetChanged()

                        // Handle Empty State
                        if (tableList.isEmpty()) {
                            layoutEmpty.visibility = View.VISIBLE
                            rvTables.visibility = View.GONE
                        } else {
                            layoutEmpty.visibility = View.GONE
                            rvTables.visibility = View.VISIBLE
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- HELPER FUNCTIONS FOR DATE/TIME ---
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault()) // 24 Hour format
        return sdf.format(Date())
    }
}