package com.example.notemakingapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.notemakingapp.R
import android.os.Handler
import androidx.lifecycle.lifecycleScope
import com.example.notemakingapp.storage.TokenManager
import kotlinx.coroutines.launch

class SplashActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            lifecycleScope.launch {
                val token = TokenManager.getAccessToken(this@SplashActivity)
                if (token != null) {
                    startActivity(Intent(this@SplashActivity, HomeActivity::class.java))
                } else {
                    startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                }
                finish()
            }
        }, 2000)
    }
}