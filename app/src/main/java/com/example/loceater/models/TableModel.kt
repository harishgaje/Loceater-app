package com.example.loceater.models

data class TableModel(
    val _id: String,
    val tableNumber: String,
    val seats: Int,
    val isReserved: Boolean = false,
    val availableTime: String? = "Now",
    val speciality: String,   // e.g., "Window View", "Candle Light"
    val imageUrl: String?,    // URL for the table image
    val isAvailable: Boolean = true // True = Active, False = Reserved
)