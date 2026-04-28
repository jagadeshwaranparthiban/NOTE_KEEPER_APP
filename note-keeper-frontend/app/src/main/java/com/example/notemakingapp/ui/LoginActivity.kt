package com.example.notemakingapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.notemakingapp.R
import com.example.notemakingapp.model.LoginRequest
import com.example.notemakingapp.network.RetrofitClient
import com.example.notemakingapp.storage.TokenManager
import kotlinx.coroutines.launch

class LoginActivity: AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerRedirect: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        loginButton = findViewById(R.id.loginButton)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        registerRedirect = findViewById(R.id.registerRedirect)

        loginButton.setOnClickListener {
            handleLogin()
        }

        registerRedirect.setOnClickListener {
            handleRegisterRedirect()
        }
    }

    fun handleLogin() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        if(email.isEmpty()) {
            emailInput.error = "Email is required"
            emailInput.requestFocus()
            return
        }

        if(password.isEmpty()) {
            passwordInput.error = "Password is required"
            passwordInput.requestFocus()
            return
        }

        val loginRequest = LoginRequest(email, password)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.login(loginRequest)
                if (response.isSuccessful) {
                    val authResponse = response.body()

                    Toast.makeText(
                        this@LoginActivity,
                        "Login successful",
                        Toast.LENGTH_SHORT
                    ).show()

                    TokenManager.saveTokens(
                        this@LoginActivity,
                        authResponse?.accessToken ?: "",
                        authResponse?.refreshToken ?: "",
                        authResponse?.expiryTime ?: 0
                    )

                    val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Toast.makeText(
                        this@LoginActivity,
                        "Error: ${response.code()} Try again later",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Network error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun handleRegisterRedirect() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}