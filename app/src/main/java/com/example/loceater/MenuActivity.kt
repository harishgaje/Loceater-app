package com.example.loceater

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.MenuAdapter
import com.example.loceater.models.MenuModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuActivity : AppCompatActivity() {

    private lateinit var rvMenu: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnPlaceOrder: Button
    private lateinit var adapter: MenuAdapter
    private var menuList = mutableListOf<MenuModel>()

    private var restaurantId: String = ""
    private var tableId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Get IDs passed from QR Code or Previous Screen
        restaurantId = intent.getStringExtra("RESTAURANT_ID") ?: ""
        tableId = intent.getStringExtra("TABLE_ID") ?: ""

        rvMenu = findViewById(R.id.rvMenu)
        tvTotal = findViewById(R.id.tvTotalPrice)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder)

        rvMenu.layoutManager = LinearLayoutManager(this)

        // Adapter with Callback to calculate total
        adapter = MenuAdapter(menuList) {
            calculateTotal()
        }
        rvMenu.adapter = adapter

        fetchMenu()

        btnPlaceOrder.setOnClickListener {
            placeOrder()
        }
    }

    private fun fetchMenu() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getMenu(restaurantId)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        menuList.clear()
                        menuList.addAll(response.body()!!)
                        adapter.notifyDataSetChanged()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun calculateTotal() {
        var total = 0.0
        for (item in menuList) {
            total += (item.price * item.quantity)
        }
        tvTotal.text = "Total: $$total"
        btnPlaceOrder.isEnabled = total > 0
    }

    private fun placeOrder() {
        // Filter items where quantity > 0
        val orderItems = menuList.filter { it.quantity > 0 }

        // Here you would call a "POST /api/orders" endpoint
        // sending the List of Items, TableID, and UserID.

        Toast.makeText(this, "Order Placed for ${orderItems.size} items!", Toast.LENGTH_LONG).show()
        finish() // Go back or show Order Status screen
    }
}