package com.example.loceater

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.bumptech.glide.Glide
import com.example.loceater.network.RetrofitClient
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RestaurantRegistrationActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var selectedImageUri: Uri? = null
    private lateinit var ivPreview: ImageView
    private var isEditMode = false

    private lateinit var etName: TextInputEditText
    private lateinit var etCuisine: TextInputEditText
    private lateinit var etAddress: TextInputEditText
    private lateinit var etTimings: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etLat: TextInputEditText
    private lateinit var etLng: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var tvTitle: TextView

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivPreview.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurant_registration)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // 1. Initialize Views (IDs now match the XML above)
        etName = findViewById(R.id.etRestName)
        etCuisine = findViewById(R.id.etCuisine)
        etAddress = findViewById(R.id.etAddress)
        etTimings = findViewById(R.id.etTimings)
        etPhone = findViewById(R.id.etPhone)
        etLat = findViewById(R.id.etLat)
        etLng = findViewById(R.id.etLng)
        ivPreview = findViewById(R.id.ivRestPreview)
        btnSave = findViewById(R.id.btnSaveRestaurant)

        // This ID now exists in the XML provided in Step 1
        tvTitle = findViewById(R.id.tvScreenTitle)

        val cardImage = findViewById<MaterialCardView>(R.id.cardImagePicker)
        val btnGetLocation = findViewById<MaterialButton>(R.id.btnGetLocation)

        cardImage.setOnClickListener { getContent.launch("image/*") }
        btnGetLocation.setOnClickListener { detectLocation() }

        checkForExistingRestaurant()

        btnSave.setOnClickListener { saveRestaurantData() }
    }

    private fun checkForExistingRestaurant() {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", null) ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getRestaurantByManager(managerId)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val data = response.body()!!

                        if (data.exists && data.restaurant != null) {
                            isEditMode = true
                            val rest = data.restaurant!!

                            tvTitle.text = "Update Business Profile"
                            btnSave.text = "Update Restaurant"

                            etName.setText(rest.name)
                            etAddress.setText(rest.address)

                            // ✅ Uses the 'phone' field we added to the model
                            etPhone.setText(rest.phone ?: "")

                            etCuisine.setText(rest.cuisine?.joinToString(", "))
                            etLat.setText(rest.lat.toString())
                            etLng.setText(rest.lng.toString())

                            if (!rest.imageUrl.isNullOrEmpty()) {
                                Glide.with(this@RestaurantRegistrationActivity)
                                    .load(rest.imageUrl)
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .into(ivPreview)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveRestaurantData() {
        val name = etName.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val lat = etLat.text.toString()
        val lng = etLng.text.toString()

        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getString("USER_ID", null)

        if (userId == null) {
            finish()
            return
        }

        if (name.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Name and Address required", Toast.LENGTH_SHORT).show()
            return
        }

        val imageUrl = selectedImageUri?.toString() ?: ""

        val params = hashMapOf(
            "managerId" to userId,
            "name" to name,
            "cuisine" to etCuisine.text.toString(),
            "address" to address,
            "timings" to etTimings.text.toString(),
            "contactPhone" to etPhone.text.toString(),
            "lat" to lat,
            "lng" to lng,
            "imageUrl" to imageUrl
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = if (isEditMode) {
                    RetrofitClient.instance.updateRestaurant(userId, params)
                } else {
                    RetrofitClient.instance.registerRestaurant(params)
                }

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val msg = if (isEditMode) "Profile Updated!" else "Created!"
                        Toast.makeText(this@RestaurantRegistrationActivity, msg, Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@RestaurantRegistrationActivity, ManagerHomeActivity::class.java))
                        finish()
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Unknown Error"
                        Toast.makeText(this@RestaurantRegistrationActivity, "Failed: $errorMsg", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RestaurantRegistrationActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun detectLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101)
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                etLat.setText(location.latitude.toString())
                etLng.setText(location.longitude.toString())
            }
        }
    }
}