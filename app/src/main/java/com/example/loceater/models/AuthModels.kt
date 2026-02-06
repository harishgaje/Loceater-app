package com.example.loceater.models

// --- AUTH DATA CLASSES ---

data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String?,
    val token: String?,
    val userId: String?,
    val name: String?,
    val isManager: Boolean = false
)

data class RestaurantResponse(
    val success: Boolean,
    val msg: String
)

// ✅ UPDATED CLASS
// This now includes both 'restaurantId' (for logic) and 'restaurant' (for UI Name/Image)
data class CheckRestaurantResponse(
    val success: Boolean,
    val exists: Boolean,
    val restaurantId: String?,

    // ✅ This field allows the Dashboard to see the Name & Image
    // Ensure you have RestaurantModel.kt in your models folder!
    val restaurant: RestaurantModel?
)