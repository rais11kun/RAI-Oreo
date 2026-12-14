/**
 * Penerapan praktikum: Modul 7 - Activity & Fragment serta Bottom Navigation dari res/menu/menu_bottom.xml.
 * Navigasi tab memakai NavHostFragment + nav_graph (androidx.navigation).
 */
package com.example.rai_oreo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.rai_oreo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.fragContainer) as NavHostFragment
        navController = navHost.navController
        NavigationUI.setupWithNavController(binding.bottomNav, navController)
    }

    /** Dipakai fragment lain untuk berpindah tab (misal dari Home ke Katalog). */
    fun bukaTab(menuId: Int) {
        if (navController.currentDestination?.id == menuId) return
        navController.navigate(
            menuId,
            null,
            NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(navController.graph.startDestinationId, false, true)
                .build()
        )
    }
}
