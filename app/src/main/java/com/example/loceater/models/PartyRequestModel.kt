package com.example.loceater.models

data class PartyRequestModel(
    val _id: String,
    val customerName: String,
    val eventType: String,    // e.g., "Birthday", "Reunion"
    val date: String,
    val guestCount: Int,
    val budget: String,
    val status: String,       // "Pending", "Approved"
    val contactPhone: String
)