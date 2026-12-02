package com.gymtracker.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.gymtracker.app.databinding.ActivityMainBinding

/** The only Activity. All screens are fragments shown by the Navigation Component. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHost.navController

        // Connects the bottom bar to the nav graph; each tab keeps its own back stack state.
        binding.bottomNav.setupWithNavController(navController)

        // Tapping the already selected tab returns to that tab's first screen
        // (instead of navigating to the same screen again).
        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }
}
