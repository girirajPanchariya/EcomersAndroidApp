
package com.cscorner.ecormersapp

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.cscorner.ecormersapp.databinding.ActivityMainBinding
import com.google.firebase.FirebaseApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        val firebaseApp = FirebaseApp.getInstance()

        Log.d(
            "FIREBASE_CHECK",
            "Project ID: ${firebaseApp.options.projectId}"
        )

        Log.d(
            "FIREBASE_CHECK",
            "Application ID: ${firebaseApp.options.applicationId}"
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Initialize NavController
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            ?: throw IllegalStateException("NavHostFragment not found")

        navController = navHost.navController

        // Connect Bottom Navigation with NavController
        NavigationUI.setupWithNavController(
            binding.bottomNavigation,
            navController
        )

        // Show/Hide Bottom Navigation based on destination
        val bottomNavDestinations = setOf(
            R.id.homeFragment,
            R.id.favoritesFragment,
            R.id.uploadProductFragment,
            R.id.profileFragment
        )

        navController.addOnDestinationChangedListener {
                _, destination, _ ->

            binding.bottomNavigation.visibility =
                if (destination.id in bottomNavDestinations) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }
    }
}
