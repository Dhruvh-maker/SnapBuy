package com.example.snapbuy.network

import com.example.snapbuy.model.Product
import retrofit2.http.GET

interface ApiService {
    @GET("products")
    suspend fun getProducts(): List<Product>
}