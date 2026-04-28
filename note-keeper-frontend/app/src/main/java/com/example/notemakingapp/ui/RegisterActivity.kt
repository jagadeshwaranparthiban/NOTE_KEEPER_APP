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
import com.example.notemakingapp.model.RegistrationRequest
import com.example.notemakingapp.network.RetrofitClient
import kotlinx.coroutines.launch

class RegisterActivity: AppCompatActivity() {

    private lateinit var usernameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var registerButton: Button
    private lateinit var loginRedirect: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        registerButton = findViewById(R.id.registerButton)
        usernameInput = findViewById(R.id.usernameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginRedirect = findViewById(R.id.loginRedirect)

        registerButton.setOnClickListener {
            handleRegister()
        }

        loginRedirect.setOnClickListener {
            handleLoginRedirect()
        }
    }

    fun handleRegister() {
        val username = usernameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        if(username.isEmpty()) {
            usernameInput.error = "Username is required"
            usernameInput.requestFocus()
            return
        }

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

        val registrationRequest = RegistrationRequest(email, username, password)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.register(registrationRequest)
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registration successful",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    val errorBody = response.errorBody()?.string()

                    Toast.makeText(
                        this@RegisterActivity,
                        "Error: ${errorBody}",
                        Toast.LENGTH_LONG
                    ).show()

                    println("REGISTER ERROR: $errorBody")
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Network error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    }

    fun handleLoginRedirect() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}