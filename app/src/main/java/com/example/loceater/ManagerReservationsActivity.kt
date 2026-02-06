package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.ReservationAdapter // ✅ Use correct Adapter
import com.example.loceater.models.ReservationModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManagerReservationsActivity : AppCompatActivity() {

    private lateinit var rvReservations: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: ReservationAdapter
    private var reservationList = mutableListOf<ReservationModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manager_reservations)
        supportActionBar?.title = "Incoming Reservations"

        // ✅ FIX 1: Match ID with XML (rvManagerReservations)
        rvReservations = findViewById(R.id.rvManagerReservations)
        layoutEmpty = findViewById(R.id.layoutEmptyReservations)

        // Setup RecyclerView
        rvReservations.layoutManager = LinearLayoutManager(this)

        // ✅ FIX 2: Correct Constructor (List + Action Lambda)
        adapter = ReservationAdapter(reservationList) { id, newStatus ->
            updateStatus(id, newStatus)
        }
        rvReservations.adapter = adapter

        fetchReservations()
    }

    private fun fetchReservations() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", null)

        if (managerId == null) {
            Toast.makeText(this, "Error: Manager not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Call API
                val response = RetrofitClient.instance.getManagerReservations(managerId)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val list = response.body()!!

                        if (list.isEmpty()) {
                            rvReservations.visibility = View.GONE
                            layoutEmpty.visibility = View.VISIBLE
                        } else {
                            rvReservations.visibility = View.VISIBLE
                            layoutEmpty.visibility = View.GONE

                            // Refresh List
                            reservationList.clear()
                            reservationList.addAll(list)
                            adapter.notifyDataSetChanged()
                        }
                    } else {
                        Toast.makeText(this@ManagerReservationsActivity, "No reservations found", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ManagerReservationsActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ✅ FIX 3: Actually Call Backend to Update Status
    private fun updateStatus(reservationId: String, status: String) {
        val params = HashMap<String, String>()
        params["status"] = status

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.updateReservationStatus(reservationId, params)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ManagerReservationsActivity, "Status Updated: $status", Toast.LENGTH_SHORT).show()
                        fetchReservations() // Refresh list to update UI color/buttons
                    } else {
                        Toast.makeText(this@ManagerReservationsActivity, "Update Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}