package com.example.loceater

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton // ✅ Added for Material Button support

class RestaurantDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurant_detail)

        // 1. Setup Transparent Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "" // Hide default title

        toolbar.setNavigationOnClickListener { finish() }

        // 2. Get Data from Intent
        // Note: Make sure keys match what you send from HomeActivity (RESTAURANT_ID vs REST_ID)
        // I updated them here to match the standard we used in previous steps ("RESTAURANT_ID")
        val restId = intent.getStringExtra("RESTAURANT_ID") ?: intent.getStringExtra("REST_ID") ?: ""
        val restName = intent.getStringExtra("RESTAURANT_NAME") ?: intent.getStringExtra("REST_NAME") ?: "Restaurant Name"

        val restAddress = intent.getStringExtra("REST_ADDRESS") ?: "123 Food Street, City Center"
        val restImage = intent.getStringExtra("REST_IMAGE") ?: ""
        val restCuisine = intent.getStringExtra("REST_CUISINE") ?: "Multi-Cuisine"
        val restRating = intent.getStringExtra("REST_RATING") ?: "4.5"

        // 3. Init Views
        val ivImage = findViewById<ImageView>(R.id.ivDetailImage)
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvCuisine = findViewById<TextView>(R.id.tvDetailCuisine)
        val tvAddress = findViewById<TextView>(R.id.tvDetailAddress)
        val tvRating = findViewById<TextView>(R.id.tvDetailRating)

        // Buttons
        val btnBook = findViewById<Button>(R.id.btnDetailBookTable)
        val btnMenu = findViewById<MaterialButton>(R.id.btnViewMenu) // ✅ New Menu Button

        // 4. Set Data
        tvName.text = restName
        tvCuisine.text = "$restCuisine • $$"
        tvAddress.text = restAddress
        tvRating.text = "$restRating ★"

        if (restImage.isNotEmpty()) {
            Glide.with(this)
                .load(restImage)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(ivImage)
        }

        // 5. Booking Action
        btnBook.setOnClickListener {
            if (restId.isNotEmpty()) {
                val intent = Intent(this, TableBookingActivity::class.java)
                intent.putExtra("RESTAURANT_ID", restId)
                intent.putExtra("RESTAURANT_NAME", restName)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Error: Restaurant ID missing", Toast.LENGTH_SHORT).show()
            }
        }

        // 6. ✅ View Menu Action (New Feature)
        btnMenu.setOnClickListener {
            if (restId.isNotEmpty()) {
                val intent = Intent(this, MenuActivity::class.java)
                intent.putExtra("RESTAURANT_ID", restId)
                intent.putExtra("RESTAURANT_NAME", restName)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Menu unavailable (ID missing)", Toast.LENGTH_SHORT).show()
            }
        }
    }
}