package com.example.loceater.network

import com.example.loceater.models.*
import com.google.gson.JsonObject
import okhttp3.ResponseBody // ✅ ADD THIS IMPORT
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- AUTH ---
    @POST("api/auth/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun loginUser(@Body request: LoginRequest): Response<AuthResponse>

    // --- RESTAURANTS ---
    @GET("api/restaurants/nearby")
    suspend fun getNearbyRestaurants(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): Response<List<RestaurantModel>>

    @GET("api/restaurants")
    suspend fun getAllRestaurants(
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null
    ): Response<List<RestaurantModel>>

    @POST("api/restaurants/register")
    suspend fun registerRestaurant(@Body body: Map<String, String>): Response<RestaurantResponse>

    // Update Restaurant (For "Edit Profile" Feature)
    @PUT("api/restaurants/update/{managerId}")
    suspend fun updateRestaurant(
        @Path("managerId") managerId: String,
        @Body params: Map<String, String>
    ): Response<JsonObject>

    @GET("api/restaurants/manager/{managerId}")
    suspend fun getRestaurantByManager(@Path("managerId") managerId: String): Response<CheckRestaurantResponse>

    // --- TABLES ---
    @POST("api/tables/add")
    suspend fun addTable(@Body body: HashMap<String, Any>): Response<JsonObject>

    @GET("api/tables/restaurant/{restId}")
    suspend fun getTables(
        @Path("restId") restId: String,
        @Query("date") date: String,
        @Query("time") time: String
    ): Response<List<TableModel>>

    // --- RESERVATIONS ---
    @POST("api/reservations/book")
    suspend fun bookTable(@Body body: HashMap<String, Any>): Response<JsonObject>

    @GET("api/reservations/manager/{managerId}")
    suspend fun getManagerReservations(@Path("managerId") id: String): Response<List<ReservationModel>>

    @PUT("api/reservations/status/{id}")
    suspend fun updateReservationStatus(
        @Path("id") id: String,
        @Body params: Map<String, String>
    ): Response<JsonObject>

    // --- PARTY ---
    @GET("api/party/requests/{managerId}")
    suspend fun getPartyRequests(@Path("managerId") id: String): Response<List<PartyRequestModel>>

    // --- MENU ---
    @POST("api/menu/add")
    suspend fun addMenuItem(@Body item: HashMap<String, Any>): Response<ResponseBody>

    @GET("api/menu/restaurant/{restId}")
    suspend fun getMenu(@Path("restId") restId: String): Response<List<MenuModel>>
}