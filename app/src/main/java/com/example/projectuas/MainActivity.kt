package com.example.projectuas

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projectuas.databinding.ActivityMainBinding
import com.example.projectuas.ui.dashboard.DashboardFragment
import com.example.projectuas.ui.inventory.InventoryFragment
import com.example.projectuas.ui.profile.ProfileFragment
import com.example.projectuas.ui.stock.StockHistoryFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_dashboard -> {
                    loadFragment(DashboardFragment())
                    true
                }
                R.id.menu_inventory -> {
                    loadFragment(InventoryFragment())
                    true
                }
                R.id.menu_transactions -> {
                    loadFragment(StockHistoryFragment())
                    true
                }
                R.id.menu_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
