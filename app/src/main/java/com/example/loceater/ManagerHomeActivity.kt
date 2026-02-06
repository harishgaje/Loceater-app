package com.example.loceater

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.loceater.models.CheckRestaurantResponse
import com.example.loceater.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManagerHomeActivity : AppCompatActivity() {

    private lateinit var tvRestaurantName: TextView
    private lateinit var ivRestaurantImage: ImageView
    private lateinit var btnSetup: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manager_home)
        supportActionBar?.hide()

        // 1. Initialize Views
        tvRestaurantName = findViewById(R.id.tvRestaurantName)
        ivRestaurantImage = findViewById(R.id.ivRestaurantImage)
        btnSetup = findViewById(R.id.btnSetupRestaurant)

        // 2. Setup Navigation
        setupDashboardNavigation()

        // 3. Setup Buttons
        btnSetup.setOnClickListener {
            startActivity(Intent(this, RestaurantRegistrationActivity::class.java))
        }

        findViewById<FloatingActionButton>(R.id.fabLogout).setOnClickListener {
            val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupDashboardNavigation() {
        // Navigate to Tables
        findViewById<CardView>(R.id.btnManageTables).setOnClickListener {
            startActivity(Intent(this, ManageTablesActivity::class.java))
        }

        // Navigate to Reservations
        findViewById<CardView>(R.id.btnViewReservations).setOnClickListener {
            startActivity(Intent(this, ManagerReservationsActivity::class.java))
        }

        // ✅ NEW: Navigate to Food Menu (Add Menu Items)
        // Make sure you added this ID (cardManageMenu) to your XML in the previous step!
        findViewById<CardView>(R.id.cardManageMenu).setOnClickListener {
            startActivity(Intent(this, AddMenuActivity::class.java))
        }

        // Navigate to Live Floor Plan
        findViewById<CardView>(R.id.btnLiveFloor).setOnClickListener {
            startActivity(Intent(this, ManagerLiveTablesActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadRestaurantData()
    }

    private fun loadRestaurantData() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", null)

        if (userId == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvRestaurantName.text = "Syncing..."
        btnSetup.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Fetch restaurant status
                val response = RetrofitClient.instance.getRestaurantByManager(userId)

                withContext(Dispatchers.Main) {
                    btnSetup.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {
                        val data: CheckRestaurantResponse = response.body()!!

                        // Check if restaurant exists
                        if (data.exists && data.restaurantId != null) {

                            // TODO: Fetch full details to show real name/image
                            tvRestaurantName.text = "My Restaurant"
                            btnSetup.text = "Edit Business Profile"
                            ivRestaurantImage.setImageResource(android.R.drawable.ic_menu_gallery)

                        } else {
                            // No restaurant found
                            tvRestaurantName.text = "Welcome Manager!"
                            btnSetup.text = "Register Restaurant"
                            ivRestaurantImage.setImageResource(android.R.color.darker_gray)

                            disableDashboardFeatures()
                        }
                    } else {
                        tvRestaurantName.text = "Dashboard Error"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvRestaurantName.text = "Connection Error"
                    e.printStackTrace()
                }
            }
        }
    }

    private fun disableDashboardFeatures() {
        val alphaValue = 0.5f
        val notRegisteredMsg = "Please Register Restaurant First"

        // Disable Tables
        val btnTables = findViewById<CardView>(R.id.btnManageTables)
        btnTables.alpha = alphaValue
        btnTables.setOnClickListener { Toast.makeText(this, notRegisteredMsg, Toast.LENGTH_SHORT).show() }

        // Disable Reservations
        val btnRes = findViewById<CardView>(R.id.btnViewReservations)
        btnRes.alpha = alphaValue
        btnRes.setOnClickListener { Toast.makeText(this, notRegisteredMsg, Toast.LENGTH_SHORT).show() }

        // ✅ NEW: Disable Menu
        val btnMenu = findViewById<CardView>(R.id.cardManageMenu)
        btnMenu.alpha = alphaValue
        btnMenu.setOnClickListener { Toast.makeText(this, notRegisteredMsg, Toast.LENGTH_SHORT).show() }

        // Disable Live Floor
        val btnLive = findViewById<CardView>(R.id.btnLiveFloor)
        btnLive.alpha = alphaValue
        btnLive.setOnClickListener { Toast.makeText(this, notRegisteredMsg, Toast.LENGTH_SHORT).show() }
    }
}