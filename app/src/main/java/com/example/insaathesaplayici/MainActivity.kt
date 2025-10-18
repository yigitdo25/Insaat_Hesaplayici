package com.example.insaathesaplayici

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment

class MainActivity : AppCompatActivity() {
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val splashImage = findViewById<ImageView>(R.id.splashImage)
        val navHostFragment = findViewById<View>(R.id.nav_host_fragment)
        val navigationBar = findViewById<View>(R.id.navigation_bar)

        // 2 saniye splash göster, sonra menüleri aç
        Handler(Looper.getMainLooper()).postDelayed({
            splashImage.visibility = View.GONE
            navHostFragment.visibility = View.VISIBLE
            navigationBar.visibility = View.VISIBLE
        }, 2000)

        // NavController'ı ayarla
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        // Alt butonlar ile geçiş
        findViewById<ImageButton>(R.id.btn_home).setOnClickListener {
            navController.navigate(R.id.HomeFragment)
        }
        findViewById<ImageButton>(R.id.btn_history).setOnClickListener {
            navController.navigate(R.id.HistoryFragment)
        }
        findViewById<ImageButton>(R.id.btn_settings).setOnClickListener {
            navController.navigate(R.id.SettingsFragment)
        }
    }
}
