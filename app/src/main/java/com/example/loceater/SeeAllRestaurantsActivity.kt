package com.example.loceater

import android.content.Intent // ✅ Add Intent Import
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.RestaurantAdapter
import com.example.loceater.models.RestaurantModel
import com.example.loceater.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SeeAllRestaurantsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RestaurantAdapter
    private var restaurantList = mutableListOf<RestaurantModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_see_all_restaurants)
        supportActionBar?.hide()

        // 1. Initialize RecyclerView
        recyclerView = findViewById(R.id.rvSeeAllRestaurants)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 2. Initialize Adapter with Click Listener (✅ FIX IS HERE)
        adapter = RestaurantAdapter(this, restaurantList) { selectedRestaurant ->
            // Navigate to Details Page when clicked
            val intent = Intent(this, RestaurantDetailActivity::class.java)
            intent.putExtra("RESTAURANT_ID", selectedRestaurant._id)
            intent.putExtra("RESTAURANT_NAME", selectedRestaurant.name)
            intent.putExtra("REST_IMAGE", selectedRestaurant.imageUrl)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        // 3. Get User Location from HomeActivity
        val userLat = intent.getDoubleExtra("USER_LAT", 0.0)
        val userLng = intent.getDoubleExtra("USER_LNG", 0.0)

        // 4. Fetch Data passing the location
        fetchRestaurantsFromDB(userLat, userLng)
    }

    private fun fetchRestaurantsFromDB(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Pass coordinates to the API to sort by distance
                val response = RetrofitClient.instance.getAllRestaurants(lat, lng)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val retrievedData = response.body()!!

                        restaurantList.clear()
                        restaurantList.addAll(retrievedData)
                        adapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this@SeeAllRestaurantsActivity,
                            "Server Error: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SeeAllRestaurantsActivity,
                        "Connection Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}