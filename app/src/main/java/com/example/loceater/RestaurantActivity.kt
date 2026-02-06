package com.example.loceater

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RestaurantActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurant)

        val restaurantName = intent.getStringExtra("RESTAURANT_NAME") ?: "Restaurant Details"
        findViewById<TextView>(R.id.tvRestaurantName).text = restaurantName
    }
}
