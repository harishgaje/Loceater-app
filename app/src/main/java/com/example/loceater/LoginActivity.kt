package com.example.loceater
import com.example.loceater.models.LoginRequest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
//import com.example.loceater.network.LoginRequest
import com.example.loceater.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. ROBUST AUTO-LOGIN CHECK
        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("IS_LOGGED_IN", false)
        val userId = prefs.getString("USER_ID", null) // Check if ID actually exists

        if (isLoggedIn && userId != null) {
            // Data is valid, proceed
            val isManager = prefs.getBoolean("IS_MANAGER", false)
            navigateToDashboard(isManager)
            return
        } else {
            // ⚠️ FIX FOR CRASH: If logged in but ID is missing (Old Data), clear everything!
            prefs.edit().clear().apply()
        }

        setContentView(R.layout.activity_login)

        // 2. Initialize Views
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvGoToRegister)

        // 3. Login Button Click
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                performServerLogin(email, password)
            } else {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            }
        }

        // 4. Go to Register Screen
        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }
    }

    private fun performServerLogin(email: String, pass: String) {
        val request = LoginRequest(email, pass)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.loginUser(request)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()!!

                        val token = data.token ?: ""
                        val userId = data.userId ?: ""
                        val name = data.name ?: "User"
                        val isManager = data.isManager

                        // Save Data
                        val prefs = getSharedPreferences("LoceaterPrefs", Context.MODE_PRIVATE)
                        prefs.edit()
                            .putString("TOKEN", token)
                            .putString("USER_ID", userId)
                            .putString("USER_NAME", name)
                            .putBoolean("IS_MANAGER", isManager)
                            .putBoolean("IS_LOGGED_IN", true)
                            .apply()

                        Toast.makeText(this@LoginActivity, "Login Successful!", Toast.LENGTH_SHORT).show()
                        navigateToDashboard(isManager)

                    } else {
                        val errorMsg = response.body()?.message ?: "Invalid Credentials"
                        Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Server Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }
        }
    }

    private fun navigateToDashboard(isManager: Boolean) {
        val intent = if (isManager) {
            Intent(this, ManagerHomeActivity::class.java)
        } else {
            Intent(this, HomeActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}