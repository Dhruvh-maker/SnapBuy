package com.example.snapbuy.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.snapbuy.data.ProductDao
import com.example.snapbuy.data.ProductDatabase
import com.example.snapbuy.model.Product
import com.example.snapbuy.network.ApiService
import com.example.snapbuy.network.TogetherAIClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.math.sqrt

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val productDao: ProductDao = ProductDatabase.getDatabase(application).productDao()
    private val apiService: ApiService = Retrofit.Builder()
        .baseUrl("https://fakestoreapi.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> get() = _products
    private val TAG = "ProductViewModel"

    init {
        fetchProducts()
    }

    fun fetchProducts() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Fetch from API and add mock data for discount and color
                val apiProducts = apiService.getProducts().map { product ->
                    product.copy(
                        discount = (0..30).random().toDouble(),
                        color = listOf("Red", "Blue", "Green", "Black").random()
                    ).also { Log.d(TAG, "Fetched Product: $it, Image URL: ${it.imageUrl}") }
                }
                // Cache in Room
                productDao.insertAll(apiProducts)
                // Update LiveData
                _products.postValue(apiProducts)
            } catch (e: Exception) {
                Log.e(TAG, "Fetch Products Error: ${e.message}", e)
                // Fallback to cached data
                val cachedProducts = productDao.getAllProducts()
                _products.postValue(cachedProducts)
            }
        }
    }

    fun searchProducts(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cachedProducts = productDao.getAllProducts()
                if (query.isEmpty()) {
                    _products.postValue(cachedProducts)
                    return@launch
                }

                // Pre-filter locally to reduce API load (top 20 matches)
                val preFilteredProducts = cachedProducts
                    .filter {
                        it.title.contains(query, ignoreCase = true) ||
                                it.description.contains(query, ignoreCase = true)
                    }
                    .take(20)

                if (preFilteredProducts.isEmpty()) {
                    _products.postValue(emptyList())
                    return@launch
                }

                val inputs = mutableListOf(query)
                inputs.addAll(preFilteredProducts.map { "${it.title} ${it.description}" })

                val response = TogetherAIClient.service.getEmbeddings(
                    com.example.snapbuy.network.EmbeddingRequest(input = inputs)
                )
                val queryEmbedding = response.data[0].embedding
                val productEmbeddings = response.data.drop(1)

                val rankedProducts = preFilteredProducts.zip(productEmbeddings).map { (product, embedding) ->
                    val score = cosineSimilarity(queryEmbedding, embedding.embedding)
                    product to score
                }.sortedByDescending { it.second }.map { it.first }

                _products.postValue(rankedProducts)
            } catch (e: Exception) {
                Log.e(TAG, "TogetherAI Error: ${e.message}", e)
                val filteredProducts = productDao.getAllProducts().filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.description.contains(query, ignoreCase = true)
                }
                _products.postValue(filteredProducts)
            }
        }
    }

    fun sortProductsByPrice() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentProducts = _products.value ?: return@launch
            val sortedProducts = currentProducts.sortedBy { it.price }
            _products.postValue(sortedProducts)
        }
    }

    fun sortProductsByDiscount() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentProducts = _products.value ?: return@launch
            val sortedProducts = currentProducts.sortedByDescending { it.discount }
            _products.postValue(sortedProducts)
        }
    }

    fun filterByColor(color: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentProducts = _products.value ?: return@launch
            val filteredProducts = if (color.isEmpty()) {
                currentProducts
            } else {
                currentProducts.filter { it.color.equals(color, ignoreCase = true) }
            }
            _products.postValue(filteredProducts)
        }
    }

    private fun cosineSimilarity(vec1: List<Double>, vec2: List<Double>): Double {
        val dotProduct = vec1.zip(vec2).sumOf { it.first * it.second }
        val norm1 = sqrt(vec1.sumOf { it * it })
        val norm2 = sqrt(vec2.sumOf { it * it })
        return if (norm1 == 0.0 || norm2 == 0.0) 0.0 else dotProduct / (norm1 * norm2)
    }
}

class ProductViewModelFactory(private val application: Application) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}