package com.example.snapbuy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbuy.databinding.ActivityCartBinding
import com.example.snapbuy.model.Product
import com.example.snapbuy.viewmodels.ProductViewModel
import com.google.android.material.snackbar.Snackbar

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var productViewModel: ProductViewModel
    private lateinit var cartAdapter: CartAdapter
    private val TAG = "CartActivity"
    private val PREFS_NAME = "auth_prefs"
    private val CART_KEY = "cart_items"
    private val cartUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "CART_UPDATED") {
                cartAdapter.updateProducts(loadCartProducts())
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar menu action
        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_delete -> {
                    clearCart()
                    true
                }
                else -> false
            }
        }

// Checkout button
        binding.buttonCheckout.setOnClickListener {
            if (loadCartProducts().isNotEmpty()) {
                showSnackbar("Proceeding to Checkout...")
                // Navigate or process order here
            } else {
                showSnackbar("Cart is empty!")
            }
        }


        // Initialize ViewModel
        productViewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        // Setup RecyclerView for cart items
        cartAdapter = CartAdapter(loadCartProducts())
        binding.recyclerViewCart.apply {
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = cartAdapter
            addItemDecoration(androidx.recyclerview.widget.DividerItemDecoration(
                this@CartActivity,
                androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
            ))
        }

        // Setup bottom navigation
        setupBottomNavigation()
        registerReceiver(cartUpdateReceiver, IntentFilter("CART_UPDATED"), RECEIVER_NOT_EXPORTED)
    }

    override fun onResume() {
        super.onResume()
        // Refresh cart items when activity resumes
        cartAdapter.updateProducts(loadCartProducts())
    }

    private fun loadCartProducts(): List<Product> {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cartJsonSet = prefs.getStringSet(CART_KEY, mutableSetOf()) ?: return emptyList()
        val gson = com.google.gson.Gson()

        return cartJsonSet.mapNotNull { json ->
            try {
                gson.fromJson(json, Product::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse product from JSON: $json", e)
                null
            }
        }
    }
    private fun clearCart() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(CART_KEY).apply()
        cartAdapter.updateProducts(emptyList())
        showSnackbar("Cart cleared")
    }


    private fun setupBottomNavigation() {
        setSelectedNavItem(binding.navHome)

        binding.navHome.setOnClickListener {
            setSelectedNavItem(it)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.navSearch.setOnClickListener {
            setSelectedNavItem(it)
            startActivity(Intent(this, SearchActivity::class.java))
            finish()
        }

        binding.navProfile.setOnClickListener {
            setSelectedNavItem(it)
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }

    private fun setSelectedNavItem(selectedView: View) {
        listOf(binding.navHome, binding.navSearch, binding.navProfile).forEach { navItem ->
            val imageView = navItem.getChildAt(0) as android.widget.ImageView
            val textView = navItem.getChildAt(1) as android.widget.TextView
            if (navItem == selectedView) {
                imageView.imageTintList = android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(this, R.color.primary_purple)
                )
                textView.setTextColor(
                    androidx.core.content.ContextCompat.getColor(this, R.color.primary_purple)
                )
            } else {
                imageView.imageTintList = android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary)
                )
                textView.setTextColor(
                    androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary)
                )
            }
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}