package com.example.loceater.models

data class RestaurantModel(
    val _id: String, // MongoDB uses _id
    val name: String,
    val cuisine: List<String>? = null,
    val address: String,
    val imageUrl: String?,
    val phone: String? = "",
    // ✅ ADDED: Required for Location/Map features to work
    val lat: Double = 0.0,
    val lng: Double = 0.0,

    // Your existing fields
    val distance: String? = "0 km",
    val specialItem: String? = "N/A",

    // ✅ Uses your separate PriceRangeModel file automatically
    val priceRange: PriceRangeModel? = null,

    val rating: Double? = 0.0
)