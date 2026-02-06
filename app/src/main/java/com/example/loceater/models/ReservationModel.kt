package com.example.loceater.models

import com.google.gson.annotations.SerializedName

data class ReservationModel(
    val _id: String,

    // ✅ Backend sends an Object, so we use a Class
    val userId: UserSummary?,

    val restaurantId: String,

    // ✅ Backend sends an Object here too
    val tableId: TableSummary?,

    val date: String,

    // Backend sends "time", not "timeSlot"
    @SerializedName("time")
    val timeSlot: String,

    val guests: Int,
    val status: String,       // "Pending", "Confirmed", "Rejected"
    val paymentMode: String?
)

// Helper Classes to handle .populate() data
data class UserSummary(
    val _id: String,
    val name: String,   // This is where "customerName" actually lives
    val phone: String?
)

data class TableSummary(
    val _id: String,
    val tableNumber: String,
    val seats: Int
)