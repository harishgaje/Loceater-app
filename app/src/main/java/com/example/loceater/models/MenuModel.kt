package com.example.loceater.models

data class MenuModel(
    val _id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val isVeg: Boolean,
    val imageUrl: String? = null,

    // UI Helper (Not from DB)
    var quantity: Int = 0
)