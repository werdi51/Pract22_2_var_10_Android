package com.example.pract_22_2_var_10

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pract_22_2_var_10.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!SharedPrefManager.isUserLoggedIn(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setupBottomNavigation()

        if (savedInstanceState == null) {
            showFragment(SearchFragment())
            binding.toolbar.title = "Поиск треков"
        }

        binding.btnLogout.setOnClickListener {
            SharedPrefManager.clearUserData(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_search -> {
                    binding.toolbar.title = "Поиск треков"
                    showFragment(SearchFragment())
                    true
                }
                R.id.nav_saved -> {
                    binding.toolbar.title = "Сохраненные треки"
                    showFragment(SavedTracksFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}