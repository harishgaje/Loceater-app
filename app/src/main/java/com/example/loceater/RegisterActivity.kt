package com.example.loceater
import com.example.loceater.models.RegisterRequest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
//import com.example.loceater.network.RegisterRequest
import com.example.loceater.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val btnRegister = findViewById<MaterialButton>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvGoToLogin)

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val phone = etPhone.text?.toString()?.trim() ?: "0000000000"

            // 1. Validate Input
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Get Role
            val selectedId = rgRole.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Select a Role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val isManager = findViewById<RadioButton>(selectedId).text.toString().contains("Manager")
            val roleStr = if (isManager) "manager" else "customer"

            // 3. CALL SERVER API
            val request = RegisterRequest(name, email, phone, password, roleStr)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = RetrofitClient.instance.registerUser(request)
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful && response.body()?.success == true) {

                            // ✨ CHANGE: Do NOT save login data here.
                            // We want them to login manually.

                            Toast.makeText(this@RegisterActivity, "Registration Successful! Please Login.", Toast.LENGTH_LONG).show()

                            // Redirect to Login Activity
                            val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                            startActivity(intent)
                            finish() // Close Register Activity

                        } else {
                            // Server Error (e.g. "User already exists")
                            val errorMsg = response.body()?.message ?: "Registration Failed"
                            Toast.makeText(this@RegisterActivity, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@RegisterActivity, "Network Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}