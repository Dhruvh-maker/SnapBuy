package com.example.snapbuy

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.snapbuy.databinding.ItemProductBinding
import com.example.snapbuy.model.Product

class ProductAdapter(private var products: List<Product>) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product, onClick: (Product) -> Unit, onAddToCart: (Product) -> Unit) {
            // Update to use new card layout view IDs
            binding.productName.text = product.title
            binding.productDescription.text = product.description

            // Get currency preference
            val sharedPrefs = binding.root.context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val isINR = sharedPrefs.getBoolean("currency_inr", false)
            val price = if (isINR) {
                // Convert to INR (1 USD = 83 INR)
                "₹${String.format("%.2f", product.price * 83.0)}"
            } else {
                "$${String.format("%.2f", product.price)}"
            }
            binding.productPrice.text = price

            // Load product image with Glide
            Glide.with(binding.productImage.context)
                .load(product.imageUrl)
                .error(android.R.drawable.stat_sys_warning)
                .into(binding.productImage)

            // Set click listeners
            binding.root.setOnClickListener { onClick(product) }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(
            products[position],
            onClick = { product ->
                val context = holder.itemView.context
                val intent = Intent(context, ProductDetailActivity::class.java).apply {
                    putExtra("PRODUCT", product)
                }
                context.startActivity(intent)
            },
            onAddToCart = { product ->
                // Add to cart functionality - you can implement this based on your cart logic
                val context = holder.itemView.context
                // Example: Add to local cart or call a cart service
                // For now, we'll just show a simple toast or snackbar
                android.widget.Toast.makeText(context, "${product.title} added to cart", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}