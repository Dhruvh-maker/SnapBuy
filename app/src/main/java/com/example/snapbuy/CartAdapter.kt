package com.example.snapbuy

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.snapbuy.databinding.ItemCartBinding
import com.example.snapbuy.model.Product

class CartAdapter(private var products: List<Product>) :
    RecyclerView.Adapter<CartAdapter.ProductViewHolder>() {

    class ProductViewHolder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.textProductTitle.text = product.title
            binding.textProductDescription.text = product.description

            val sharedPrefs = binding.root.context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val isINR = sharedPrefs.getBoolean("currency_inr", false)
            val price = if (isINR) {
                "₹${String.format("%.2f", product.price * 83.0)}"
            } else {
                "$${String.format("%.2f", product.price)}"
            }
            binding.textProductPrice.text = price

            // Load product image
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_sys_warning)
                .into(binding.imageProduct)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}