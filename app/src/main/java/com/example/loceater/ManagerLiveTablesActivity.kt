package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout // ✅ Import this
import com.example.loceater.adapters.TableAdapter
import com.example.loceater.models.TableModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManagerLiveTablesActivity : AppCompatActivity() {

    private lateinit var rvLiveTables: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout // ✅ Add Variable
    private lateinit var adapter: TableAdapter
    private var tableList = mutableListOf<TableModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manager_live_tables)
        supportActionBar?.hide()

        // 1. Initialize Views
        rvLiveTables = findViewById(R.id.rvLiveTables)
        layoutEmpty = findViewById(R.id.layoutEmptyState)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout) // ✅ Initialize

        // 2. Setup RecyclerView
        rvLiveTables.layoutManager = GridLayoutManager(this, 2)

        adapter = TableAdapter(tableList) { table ->
            // On Click: Show simple status Toast
            val status = if (table.isReserved) "Occupied until ${table.availableTime}" else "Available Now"
            Toast.makeText(this, "Table ${table.tableNumber}: $status", Toast.LENGTH_SHORT).show()
        }
        rvLiveTables.adapter = adapter

        // 3. ✅ Setup Swipe to Refresh Listener
        swipeRefreshLayout.setOnRefreshListener {
            loadLiveTables()
        }

        // 4. Initial Fetch
        loadLiveTables()
    }

    override fun onResume() {
        super.onResume()
        loadLiveTables()
    }

    private fun loadLiveTables() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", null)

        if (managerId == null) {
            swipeRefreshLayout.isRefreshing = false // Stop animation if user not found
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Step 1: Get Restaurant Info
                val rResponse = RetrofitClient.instance.getRestaurantByManager(managerId)

                withContext(Dispatchers.Main) {
                    if (rResponse.isSuccessful && rResponse.body() != null) {
                        val data = rResponse.body()!!

                        if (data.exists && data.restaurantId != null) {
                            val restaurantId = data.restaurantId!!
                            fetchTablesFromDB(restaurantId)
                        } else {
                            Toast.makeText(this@ManagerLiveTablesActivity, "No Restaurant Found", Toast.LENGTH_SHORT).show()
                            swipeRefreshLayout.isRefreshing = false // ✅ Stop Animation
                        }
                    } else {
                        swipeRefreshLayout.isRefreshing = false // ✅ Stop Animation
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ManagerLiveTablesActivity, "Sync Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    swipeRefreshLayout.isRefreshing = false // ✅ Stop Animation
                }
            }
        }
    }

    private fun fetchTablesFromDB(restId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Pass Current Date & Time to see LIVE STATUS
                val today = getCurrentDate()
                val now = getCurrentTime()

                val response = RetrofitClient.instance.getTables(restId, today, now)

                withContext(Dispatchers.Main) {
                    // ✅ Always stop refreshing regardless of success/fail
                    swipeRefreshLayout.isRefreshing = false

                    if (response.isSuccessful && response.body() != null) {
                        tableList.clear()
                        tableList.addAll(response.body()!!)
                        adapter.notifyDataSetChanged()

                        // Show/Hide Logic
                        if (tableList.isEmpty()) {
                            layoutEmpty.visibility = View.VISIBLE
                            rvLiveTables.visibility = View.GONE
                        } else {
                            layoutEmpty.visibility = View.GONE
                            rvLiveTables.visibility = View.VISIBLE
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    swipeRefreshLayout.isRefreshing = false // ✅ Stop Animation
                    e.printStackTrace()
                }
            }
        }
    }

    // --- HELPER FUNCTIONS ---
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault()) // 24 Hour format
        return sdf.format(Date())
    }
}