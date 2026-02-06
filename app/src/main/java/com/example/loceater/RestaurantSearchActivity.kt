package com.example.loceater

import android.content.Intent // ✅ Add this import
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.RestaurantAdapter
import com.example.loceater.models.RestaurantModel
import com.example.loceater.network.RetrofitClient
import com.google.android.material.chip.Chip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class RestaurantSearchActivity : AppCompatActivity() {

    private lateinit var rvRestaurants: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: RestaurantAdapter

    private lateinit var chipTopRated: Chip
    private lateinit var chipVeg: Chip
    private lateinit var chipBudget: Chip
    private lateinit var chipSortDist: Chip

    private var fullList = mutableListOf<RestaurantModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurant_search)
        supportActionBar?.hide()

        // Init Views
        rvRestaurants = findViewById(R.id.rvAllRestaurants)
        etSearch = findViewById(R.id.etSearchRestaurants)
        layoutEmpty = findViewById(R.id.layoutEmptySearch)

        chipTopRated = findViewById(R.id.chipTopRated)
        chipVeg = findViewById(R.id.chipVeg)
        chipBudget = findViewById(R.id.chipBudget)
        chipSortDist = findViewById(R.id.chipSortDist)

        rvRestaurants.layoutManager = LinearLayoutManager(this)

        // ✅ FIX: Added the missing click listener lambda
        adapter = RestaurantAdapter(this, fullList) { selectedRestaurant ->
            // Navigate to Details Page when clicked
            val intent = Intent(this, RestaurantDetailActivity::class.java)
            intent.putExtra("RESTAURANT_ID", selectedRestaurant._id)
            intent.putExtra("RESTAURANT_NAME", selectedRestaurant.name)
            intent.putExtra("REST_IMAGE", selectedRestaurant.imageUrl)
            startActivity(intent)
        }
        rvRestaurants.adapter = adapter

        fetchAllRestaurants()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { applyFilters() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        chipTopRated.setOnCheckedChangeListener { _, _ -> applyFilters() }
        chipVeg.setOnCheckedChangeListener { _, _ -> applyFilters() }
        chipBudget.setOnCheckedChangeListener { _, _ -> applyFilters() }

        chipSortDist.setOnClickListener {
            fullList.sortBy {
                // Safely handle distance string cleaning
                it.distance?.replace("km", "")?.replace(" ", "")?.trim()?.toDoubleOrNull() ?: 0.0
            }
            applyFilters()
            Toast.makeText(this, "Sorted by Nearest", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchAllRestaurants() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getAllRestaurants()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        fullList.clear()
                        fullList.addAll(response.body()!!)
                        applyFilters()
                    } else {
                        Toast.makeText(this@RestaurantSearchActivity, "No restaurants found", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RestaurantSearchActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun applyFilters() {
        val query = etSearch.text.toString().lowercase(Locale.getDefault())
        var filtered: MutableList<RestaurantModel> = ArrayList(fullList)

        // 1. Text Search
        if (query.isNotEmpty()) {
            filtered = filtered.filter { restaurant ->
                val nameMatch = restaurant.name.lowercase(Locale.getDefault()).contains(query)
                val cuisineMatch = restaurant.cuisine?.any {
                    it.toString().lowercase(Locale.getDefault()).contains(query)
                } == true
                nameMatch || cuisineMatch
            }.toMutableList()
        }

        // 2. Top Rated
        if (chipTopRated.isChecked) {
            filtered = filtered.filter {
                (it.rating?.toString()?.toDoubleOrNull() ?: 0.0) >= 4.0
            }.toMutableList()
        }

        // 3. Pure Veg
        if (chipVeg.isChecked) {
            filtered = filtered.filter { restaurant ->
                restaurant.cuisine?.any {
                    val type = it.toString().lowercase(Locale.getDefault())
                    type.contains("veg") && !type.contains("non")
                } == true
            }.toMutableList()
        }

        // 4. Budget
        if (chipBudget.isChecked) {
            filtered = filtered.filter {
                (it.priceRange?.max ?: 1000) <= 300
            }.toMutableList()
        }

        if (filtered.isEmpty()) {
            rvRestaurants.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvRestaurants.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE
            adapter.updateData(filtered)
        }
    }
}