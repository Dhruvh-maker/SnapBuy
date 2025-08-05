package com.example.snapbuy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbuy.databinding.ActivityMainBinding
import com.example.snapbuy.viewmodels.ProductViewModel
import com.example.snapbuy.viewmodels.ProductViewModelFactory
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var productViewModel: ProductViewModel
    private lateinit var productAdapter: ProductAdapter
    private val PREFS_NAME = "auth_prefs"
    private val KEY_USERNAME = "username"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ViewModel
        val factory = ProductViewModelFactory(application)
        productViewModel = ViewModelProvider(this, factory)[ProductViewModel::class.java]

        // Setup RecyclerView
        productAdapter = ProductAdapter(emptyList())
        binding.recyclerViewProducts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = productAdapter
            addItemDecoration(androidx.recyclerview.widget.DividerItemDecoration(
                this@MainActivity,
                androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
            ))
        }

        // Observe products and update adapter
        productViewModel.products.observe(this) { products ->
            productAdapter.updateProducts(products)
            if (products.isNotEmpty()) {
                showSnackbar("${products.size} products loaded")
            }
        }

        // Load user info and set welcome message
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val username = prefs.getString(KEY_USERNAME, "User") ?: "User"
        binding.welcomeTextView.text = "Welcome $username"

        // Fetch initial products
        productViewModel.fetchProducts()

        // Setup toolbar
        setSupportActionBar(binding.toolbar)

        // Setup bottom navigation
        setupBottomNav()

        // Setup cart button
        setupCartButton()
    }

    private fun setupBottomNav() {
        // Set the home item as selected by default (assuming this is the home/search screen)
        binding.bottomNavigation.selectedItemId = R.id.nav_home

        binding.bottomNavigation.setOnNavigationItemSelectedListener { item: MenuItem ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on MainActivity (home/search), no action needed
                    true
                }
                R.id.nav_search -> {
                    // Already on MainActivity (home/search), no action needed
                    startActivity(Intent(this, SearchActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupCartButton() {
        binding.cartButton.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}