package com.example.loceater

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.example.loceater.adapters.OfferAdapter
import com.example.loceater.adapters.RestaurantAdapter
import com.example.loceater.models.OfferModel
import com.example.loceater.models.RestaurantModel
import com.example.loceater.network.RetrofitClient
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.Math.abs

class HomeActivity : AppCompatActivity() {

    private lateinit var rvRestaurants: RecyclerView
    private lateinit var viewPager: ViewPager2
    private lateinit var btnTableBooking: LinearLayout
    private lateinit var btnRecent: LinearLayout
    private lateinit var btnParty: LinearLayout
    private lateinit var tvHello: TextView
    private lateinit var profileIcon: CardView
    private lateinit var tvSeeAllRestaurants: TextView

    // Data Holders
    private var offerList = ArrayList<OfferModel>()
    private var restaurantList = mutableListOf<RestaurantModel>()
    private lateinit var restaurantAdapter: RestaurantAdapter

    // Location
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0

    // Auto Scroll Handler
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        supportActionBar?.hide()

        initViews()

        // 1. Initialize Adapter with CLICK LISTENER
        restaurantAdapter = RestaurantAdapter(this, restaurantList) { selectedRestaurant ->
            // ✅ FIX: Changed 'RestaurantDetailsActivity' to 'RestaurantDetailActivity' (Singular)
            val intent = Intent(this, RestaurantDetailActivity::class.java)
            intent.putExtra("RESTAURANT_ID", selectedRestaurant._id)
            intent.putExtra("RESTAURANT_NAME", selectedRestaurant.name) // Pass name for smoother transition
            intent.putExtra("REST_IMAGE", selectedRestaurant.imageUrl)  // Pass image if available
            startActivity(intent)
        }
        rvRestaurants.adapter = restaurantAdapter

        // 2. Personalization
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("USER_NAME", "Foodie") ?: "Foodie"
        tvHello.text = "Hello, $userName \uD83D\uDC4B"

        // 3. Setup UI features
        setupNavigation()
        setupOffersList()
        setupCarouselEffect()
        setupAutoScroll()

        // 4. Start Location Fetch
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        checkPermissionAndFetchLocation()
    }

    private fun initViews() {
        rvRestaurants = findViewById(R.id.rvRestaurants)
        viewPager = findViewById(R.id.viewPagerOffers)
        btnTableBooking = findViewById(R.id.btnTableBooking)
        btnRecent = findViewById(R.id.btnRecent)
        btnParty = findViewById(R.id.btnParty)
        tvHello = findViewById(R.id.tvHello)
        profileIcon = findViewById(R.id.cvProfile)
        tvSeeAllRestaurants = findViewById(R.id.tvSeeAllRestaurants)

        rvRestaurants.layoutManager = LinearLayoutManager(this)
        rvRestaurants.isNestedScrollingEnabled = false
    }

    private fun setupNavigation() {
        btnTableBooking.setOnClickListener {
            startActivity(Intent(this, RestaurantSearchActivity::class.java))
        }

        btnRecent.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        btnParty.setOnClickListener {
            startActivity(Intent(this, PartyActivity::class.java))
        }

        profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        tvSeeAllRestaurants.setOnClickListener {
            val intent = Intent(this, SeeAllRestaurantsActivity::class.java)
            intent.putExtra("USER_LAT", currentLat)
            intent.putExtra("USER_LNG", currentLng)
            startActivity(intent)
        }
    }

    private fun setupOffersList() {
        offerList.clear()
        offerList.add(OfferModel("Free Drink", "Pizza Haven", "PROMO"))
        offerList.add(OfferModel("BOGO", "Burger King", "DEAL"))
        offerList.add(OfferModel("20% Off", "Sushi World", "HOT"))
        viewPager.adapter = OfferAdapter(offerList)
    }

    private fun setupCarouselEffect() {
        viewPager.clipToPadding = false
        viewPager.clipChildren = false
        viewPager.offscreenPageLimit = 3
        viewPager.getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_NEVER

        val compositePageTransformer = CompositePageTransformer()
        compositePageTransformer.addTransformer(MarginPageTransformer(40))
        compositePageTransformer.addTransformer { page, position ->
            val r = 1 - abs(position)
            page.scaleY = 0.85f + r * 0.15f
        }
        viewPager.setPageTransformer(compositePageTransformer)
    }

    private fun setupAutoScroll() {
        runnable = Runnable {
            val itemCount = viewPager.adapter?.itemCount ?: 0
            if (itemCount > 0) {
                viewPager.currentItem = (viewPager.currentItem + 1) % itemCount
                handler.postDelayed(runnable, 3000)
            }
        }
        handler.postDelayed(runnable, 3000)
    }

    private fun checkPermissionAndFetchLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            fetchUserLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchUserLocation()
        }
    }

    private fun fetchUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                currentLat = location.latitude
                currentLng = location.longitude
                getNearbyRestaurantsFromApi(currentLat, currentLng)
            } else {
                Toast.makeText(this, "Fetching location...", Toast.LENGTH_SHORT).show()
                getNearbyRestaurantsFromApi(0.0, 0.0)
            }
        }
    }

    private fun getNearbyRestaurantsFromApi(lat: Double, long: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getNearbyRestaurants(lat, long)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val fullList = response.body()!!

                        if (fullList.isNotEmpty()) {
                            restaurantList.clear()
                            restaurantList.addAll(fullList.take(5))
                            restaurantAdapter.notifyDataSetChanged()
                        } else {
                            Toast.makeText(this@HomeActivity, "No restaurants nearby", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@HomeActivity, "Server Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@HomeActivity, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(runnable)
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(runnable, 3000)
    }
}