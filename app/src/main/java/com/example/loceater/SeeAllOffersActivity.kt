package com.example.loceater

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.adapters.OfferAdapter
import com.example.loceater.models.OfferModel

class SeeAllOffersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_see_all_offers)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        val rv = findViewById<RecyclerView>(R.id.rvAllOffers)
        rv.layoutManager = LinearLayoutManager(this)

        val offerList = listOf(
            OfferModel("Free Drink - Pizza Haven", "4.2 • 1.2 km away", "PROMO"),
            OfferModel("BOGO - Burger King", "4.5 • 2.5 km away", "BOGO"),
            OfferModel("20% Off - Sushi World", "4.8 • 3.0 km away", "DEAL"),
            OfferModel("Weekend Deal - Taco Bell", "4.3 • 5.0 km away", "HOT"),
            OfferModel("Family Pack - KFC", "4.0 • 1.0 km away", "DEAL"),
            OfferModel("Lunch Special - Subway", "4.1 • 0.5 km away", "PROMO")
        )

        rv.adapter = OfferAdapter(offerList)
    }
}
