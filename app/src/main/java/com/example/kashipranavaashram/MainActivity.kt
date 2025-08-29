package com.example.kashipranavaashram

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.kashipranavaashram.databinding.ActivityMainBinding
import com.example.kashipranavaashram.ui.AdminFragment
import com.example.kashipranavaashram.ui.AccommodationFragment
import com.example.kashipranavaashram.ui.HomeFragment
import com.example.kashipranavaashram.ui.DonationsFragment
import com.example.kashipranavaashram.ui.SevasFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isProgrammaticBottomNavSelection: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        if (savedInstanceState == null) {
            switchTo(HomeFragment(), addToBackStack = false)
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (isProgrammaticBottomNavSelection) return@setOnItemSelectedListener true
            when (item.itemId) {
                R.id.nav_home -> switchTo(HomeFragment(), addToBackStack = false)
                R.id.nav_accommodation -> switchTo(AccommodationFragment(), addToBackStack = true)
                R.id.nav_sevas -> switchTo(SevasFragment(), addToBackStack = true)
                R.id.nav_donations -> switchTo(DonationsFragment(), addToBackStack = true)
                R.id.nav_admin -> switchTo(AdminFragment(), addToBackStack = true)
                else -> false
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateUIForCurrentFragment()
        }
    }

    private fun switchTo(fragment: Fragment, addToBackStack: Boolean): Boolean {
        val current = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        if (current != null && current::class == fragment::class) {
            updateToolbarForFragment(fragment)
            return true
        }

        if (!addToBackStack) {
            supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

        supportFragmentManager.commit {
            replace(R.id.nav_host_fragment, fragment)
            if (addToBackStack) addToBackStack(fragment::class.java.simpleName)
        }
        updateToolbarForFragment(fragment)
        return true
    }

    private fun updateToolbarForFragment(fragment: Fragment) {
        when (fragment) {
            is HomeFragment -> {
                binding.toolbar.title = getString(R.string.app_name)
                supportActionBar?.setDisplayHomeAsUpEnabled(false)
                setBottomNavSelectedSilently(R.id.nav_home)
            }
            is AccommodationFragment -> {
                binding.toolbar.title = "Accommodation"
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
                setBottomNavSelectedSilently(R.id.nav_accommodation)
            }
            is SevasFragment -> {
                binding.toolbar.title = "Sevas"
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
                setBottomNavSelectedSilently(R.id.nav_sevas)
            }
            is DonationsFragment -> {
                binding.toolbar.title = "Donations"
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
                setBottomNavSelectedSilently(R.id.nav_donations)
            }
            is AdminFragment -> {
                binding.toolbar.title = "Admin"
                supportActionBar?.setDisplayHomeAsUpEnabled(true)
                setBottomNavSelectedSilently(R.id.nav_admin)
            }
        }
    }

    private fun updateUIForCurrentFragment() {
        val current = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        if (current != null) updateToolbarForFragment(current)
    }

    private fun setBottomNavSelectedSilently(itemId: Int) {
        if (binding.bottomNavigation.selectedItemId == itemId) return
        isProgrammaticBottomNavSelection = true
        binding.bottomNavigation.selectedItemId = itemId
        isProgrammaticBottomNavSelection = false
    }
}