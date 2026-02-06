package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.PartyRequestAdapter
import com.example.loceater.models.PartyRequestModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManagePartyActivity : AppCompatActivity() {

    private lateinit var rvParties: RecyclerView
    private lateinit var adapter: PartyRequestAdapter
    private var partyList = mutableListOf<PartyRequestModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // You need to create this layout file with a RecyclerView
        setContentView(R.layout.activity_manage_party)

        rvParties = findViewById(R.id.rvPartyRequests)
        rvParties.layoutManager = LinearLayoutManager(this)

        // Reuse similar adapter logic as Reservations but for Party Models
        adapter = PartyRequestAdapter(partyList) { id, status ->
            updatePartyStatus(id, status)
        }
        rvParties.adapter = adapter

        fetchPartyRequests()
    }

    private fun fetchPartyRequests() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", "")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getPartyRequests(managerId!!)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        partyList.clear()
                        partyList.addAll(response.body()!!)
                        adapter.notifyDataSetChanged()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updatePartyStatus(id: String, status: String) {
        // ... Implementation similar to Reservation Update ...
    }
}