package com.example.loceater

import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loceater.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddMenuActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etCategory: EditText
    private lateinit var etDesc: EditText
    private lateinit var switchVeg: SwitchMaterial
    private lateinit var btnAdd: MaterialButton
    private lateinit var ivImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_menu)
        supportActionBar?.hide()

        // 1. Initialize Views
        etName = findViewById(R.id.etItemName)
        etPrice = findViewById(R.id.etPrice)
        etCategory = findViewById(R.id.etCategory)
        etDesc = findViewById(R.id.etDesc)
        switchVeg = findViewById(R.id.switchVeg)
        btnAdd = findViewById(R.id.btnAddItem)
        ivImage = findViewById(R.id.ivItemImage)

        // 2. Button Listener
        btnAdd.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val name = etName.text.toString().trim()
        val priceStr = etPrice.text.toString().trim()
        val category = etCategory.text.toString().trim()
        val desc = etDesc.text.toString().trim()
        val isVeg = switchVeg.isChecked

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null) {
            Toast.makeText(this, "Invalid Price", Toast.LENGTH_SHORT).show()
            return
        }

        saveItemToBackend(name, price, category, desc, isVeg)
    }

    private fun saveItemToBackend(name: String, price: Double, category: String, desc: String, isVeg: Boolean) {
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val managerId = prefs.getString("USER_ID", null)

        if (managerId == null) {
            Toast.makeText(this, "Error: Manager not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Step 1: Get Restaurant ID using Manager ID
                val rResponse = RetrofitClient.instance.getRestaurantByManager(managerId)

                if (rResponse.isSuccessful && rResponse.body() != null) {
                    val restaurantId = rResponse.body()!!.restaurantId

                    if (restaurantId != null) {
                        // Step 2: Prepare Data
                        val params = HashMap<String, Any>()
                        params["restaurantId"] = restaurantId
                        params["name"] = name
                        params["price"] = price
                        params["category"] = category
                        params["description"] = desc
                        params["isVeg"] = isVeg
                        // params["imageUrl"] = "..." // Logic for image upload would go here

                        // Step 3: Send to API
                        val addResponse = RetrofitClient.instance.addMenuItem(params)

                        withContext(Dispatchers.Main) {
                            if (addResponse.isSuccessful) {
                                Toast.makeText(this@AddMenuActivity, "Item Added Successfully!", Toast.LENGTH_LONG).show()
                                finish() // Close the screen
                            } else {
                                Toast.makeText(this@AddMenuActivity, "Failed to add item", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@AddMenuActivity, "No Restaurant linked to this account", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AddMenuActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}