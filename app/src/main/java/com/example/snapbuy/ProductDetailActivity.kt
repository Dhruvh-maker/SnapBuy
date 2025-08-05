package com.example.snapbuy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.snapbuy.databinding.ActivityProductDetailBinding
import com.example.snapbuy.model.Product
import com.google.android.material.snackbar.Snackbar

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding
    private val TAG = "ProductDetailActivity"
    private val PREFS_NAME = "auth_prefs"
    private val CART_KEY = "cart_items"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get product from Intent
        val product = intent.getParcelableExtra<Product>("PRODUCT")
        if (product == null) {
            Log.e(TAG, "No product provided in Intent")
            finish()
            return
        }

        // Log product data for debugging
        Log.d(TAG, "Product: $product, Image URL: ${product.imageUrl}")

        // Get currency preference
        val sharedPrefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isINR = sharedPrefs.getBoolean("currency_inr", false)
        val price = if (isINR) {
            "₹${String.format("%.2f", product.price * 83.0)}"
        } else {
            "$${String.format("%.2f", product.price)}"
        }

        // Populate UI with product details
        binding.textProductTitle.text = product.title
        binding.textProductPrice.text = price
        binding.textProductDiscount.text = "Discount: ${product.discount}%"
        binding.textProductColor.text = "Color: ${product.color.ifEmpty { "Unknown" }}"
        binding.textProductCategory.text = "Category: ${product.category}"
        binding.textProductDescription.text = product.description

        // Load image with Glide
        Glide.with(this)
            .load(product.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.stat_sys_warning)
            .into(binding.imageProductDetail)
            .also { Log.d(TAG, "Glide loading image: ${product.imageUrl}") }

        // Back button
        binding.buttonBack.setOnClickListener {
            finish()
        }

        // Add to Cart button
        // In ProductDetailActivity.kt, modify the add to cart button click listener:
        binding.addToCartButton.setOnClickListener {
            val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val gson = com.google.gson.Gson()

            val existingJson = prefs.getStringSet(CART_KEY, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
            val productJson = gson.toJson(product)

            // Avoid duplicate
            if (!existingJson.contains(productJson)) {
                existingJson.add(productJson)
                prefs.edit().putStringSet(CART_KEY, existingJson).apply()
                showSnackbar("Added to cart: ${product.title}")

                // Broadcast to update cart
                sendBroadcast(Intent("CART_UPDATED"))
            } else {
                showSnackbar("${product.title} is already in cart")
            }
        }

    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}