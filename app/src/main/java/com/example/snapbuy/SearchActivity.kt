package com.example.snapbuy

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbuy.databinding.ActivitySearchBinding
import com.example.snapbuy.model.Product as ModelProduct
import com.example.snapbuy.viewmodels.ProductViewModel
import com.example.snapbuy.viewmodels.ProductViewModelFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.result.ActivityResultLauncher

// ML Kit imports for REAL object detection
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

// Local Product Data Class for SearchActivity
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val discount: Int,
    val description: String,
    val imageUrl: String,
    val category: String,
    val keywords: List<String>
)

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var adapter: ProductAdapter
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private var selectedImageBitmap: Bitmap? = null
    private var currentPhotoPath: String = ""
    private var photoUri: Uri? = null

    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(application)
    }

    // Enhanced Dummy Products Database with more keywords
    private val dummyProducts = listOf(
        Product(
            id = 1,
            name = "Apple iPhone 14 Pro",
            price = 999.99,
            discount = 10,
            description = "Latest iPhone with A16 Bionic chip, ProRAW photography, and Dynamic Island. Premium smartphone with exceptional camera quality.",
            imageUrl = "https://imgs.search.brave.com/Ti1yJ2SD2IekSD6ZqwJRF80oxyoylDwUOt0rWTjgujU/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9tLm1l/ZGlhLWFtYXpvbi5j/b20vaW1hZ2VzL0kv/NDEzbGk5dllnc0wu/anBn",
            category = "Electronics",
            keywords = listOf("Mobile phone", "Smartphone", "Electronics", "Communication device", "Gadget", "Phone", "Cell phone", "Device", "Technology", "Apple", "iPhone")
        ),
        Product(
            id = 2,
            name = "Samsung Galaxy S23",
            price = 899.99,
            discount = 15,
            description = "Flagship Android smartphone with advanced camera system and powerful performance.",
            imageUrl = "https://imgs.search.brave.com/OPNTFSqRufhigGrOZubjkVCW92M-66dD3JLE_5WYAWc/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly93d3cu/cGhvbmVwbGFjZWtl/bnlhLmNvbS93cC1j/b250ZW50L3VwbG9h/ZHMvMjAyMi8wNi9T/YW1zdW5nLUdhbGF4/eS1TMjMtNUctYy5q/cGc",
            category = "Electronics",
            keywords = listOf("Mobile phone", "Smartphone", "Electronics", "Communication device", "Phone", "Cell phone", "Device", "Technology", "Samsung", "Galaxy", "Android")
        ),
        Product(
            id = 3,
            name = "Nike Air Max 270",
            price = 150.00,
            discount = 25,
            description = "Comfortable running shoes with Air Max technology.",
            imageUrl = "https://imgs.search.brave.com/lPJbmIJVagCJacMvoyRuTB13AEf-acfj0p5i_Siy3cI/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9zbmVh/a2VybmV3cy5jb20v/d3AtY29udGVudC91/cGxvYWRzLzIwMjUv/MDUvbmlrZS1haXIt/bWF4LTI3MC1tbGIt/Y2l0eS1jb25uZWN0/LXdhc2hpbmd0b24t/bmF0aW9uYWxzLTcu/anBn",
            category = "Footwear",
            keywords = listOf("Footwear", "Shoe", "Fashion accessory", "Clothing", "Sneaker", "Running shoe", "Athletic shoe", "Sports shoe", "Nike", "Air Max", "Trainer")
        ),
        Product(
            id = 4,
            name = "MacBook Air M2",
            price = 1199.99,
            discount = 5,
            description = "Ultra-thin laptop with M2 chip and all-day battery life.",
            imageUrl = "https://imgs.search.brave.com/jWMQcjybIEHNOw7lNoUOJuekLdrQkJkHvMu6RpAQYgk/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9odHRw/Mi5tbHN0YXRpYy5j/b20vRF9RX05QXzJY/Xzc4MTU0MS1NTEE1/MTM1NjQxNzI5MV8w/ODIwMjItRS53ZWJw",
            category = "Electronics",
            keywords = listOf("Laptop", "Computer", "Electronics", "Personal computer", "MacBook", "Apple", "Notebook", "PC", "Technology", "Device")
        ),
        Product(
            id = 5,
            name = "Sony WH-1000XM4 Headphones",
            price = 349.99,
            discount = 30,
            description = "Industry-leading noise canceling headphones.",
            imageUrl = "https://imgs.search.brave.com/Si8mAOmR2PiWieJv2dfohYcMBJsRi-uWratZfINzyx8/rs:fit:0:180:1:0/g:ce/aHR0cHM6Ly9pLmVi/YXlpbWcuY29tL2lt/YWdlcy9nLzdPUUFB/ZVN3ZE9Ob2NZcDgv/cy1sMjI1LmpwZw",
            category = "Electronics",
            keywords = listOf("Headphones", "Electronics", "Audio equipment", "Sound", "Music", "Sony", "Audio", "Wireless", "Bluetooth", "Noise canceling")
        ),
        Product(
            id = 6,
            name = "Ray-Ban Aviator Sunglasses",
            price = 154.99,
            discount = 15,
            description = "Classic aviator sunglasses with polarized lenses.",
            imageUrl = "https://imgs.search.brave.com/Ehg8dncoZWnBUrPnzJGB1HeR90xP3BL6Z0LyJNJIXMo/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly91LW1l/cmNhcmktaW1hZ2Vz/Lm1lcmNkbi5uZXQv/cGhvdG9zL20yNTY4/MzUzNTU3NV8xLmpw/Zz93aWR0aD0yNTYw/JnF1YWxpdHk9NzUm/Xz0xNzUzNDk3MzYw",
            category = "Accessories",
            keywords = listOf("Sunglasses", "Glasses", "Fashion accessory", "Eyewear", "Ray-Ban", "Aviator", "Accessory", "Style", "Fashion", "Shades")
        ),
        Product(
            id = 7,
            name = "Apple Watch Series 8",
            price = 399.99,
            discount = 20,
            description = "Advanced smartwatch with health monitoring features.",
            imageUrl = "https://imgs.search.brave.com/p6EnaMkeAo4u2zPE9D_ab1Twd_I_qD9plWvR45SSXmo/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9pbWFn/ZXMtbmEuc3NsLWlt/YWdlcy1hbWF6b24u/Y29tL2ltYWdlcy9J/LzcxUzV3bkVVM2JM/LmpwZw",
            category = "Electronics",
            keywords = listOf("Watch", "Smartwatch", "Electronics", "Wearable technology", "Apple Watch", "Fitness tracker", "Health", "Technology", "Wearable", "Smart device")
        ),
        Product(
            id = 8,
            name = "Canon EOS R5 Camera",
            price = 3899.99,
            discount = 8,
            description = "Professional mirrorless camera with 8K video recording.",
            imageUrl = "https://imgs.search.brave.com/ifOJB5Oe8qwXp04NbXcp0vqw1dePc6s_ymEG-GgnABs/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly8zLmlt/Zy1kcHJldmlldy5j/b20vZmlsZXMvcC9F/flRTNTkweDB-YXJ0/aWNsZXMvOTQyNDc4/MTcyMy9Qcm9kdWN0/LVBob3Rvcy9DYW5v/bl9FT1NfUjVfSUlf/RnJvbnQuanBlZw",
            category = "Electronics",
            keywords = listOf("Camera", "Electronics", "Photography equipment", "Canon", "DSLR", "Professional camera", "Video camera", "Photography", "Technology", "Mirrorless")
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchInput()
        setupCameraButton()
        setupGalleryButton()
        setupSearchButton()
        setupBottomNav()
        registerLaunchers()

        adapter.updateProducts(emptyList())
        viewModel.products.observe(this) { products ->
            adapter.updateProducts(products)
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(emptyList())
        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSearchResults.adapter = adapter
    }

    private fun setupSearchInput() {
        val editText = binding.searchEditText

        editText.doOnTextChanged { text, _, _, _ ->
            if (text?.isNotEmpty() == true) {
                searchProductsByText(text.toString())
            } else {
                adapter.updateProducts(emptyList())
            }
        }
    }

    private fun setupCameraButton() {
        binding.cameraButton.setOnClickListener {
            takePhoto()
        }
    }

    private fun setupGalleryButton() {
        binding.galleryButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply {
                type = "image/*"
            }
            galleryLauncher.launch(intent)
        }
    }

    private fun setupSearchButton() {
        binding.searchButton.setOnClickListener {
            val query = binding.searchEditText.text.toString()
            if (query.isNotEmpty()) {
                searchProductsByText(query)
            } else if (selectedImageBitmap != null) {
                performRealImageSearch(selectedImageBitmap!!)
            } else {
                Toast.makeText(this, "Please enter text or select an image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_search -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = filesDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun takePhoto() {
        val photoFile: File = createImageFile()
        photoUri = FileProvider.getUriForFile(
            this,
            "com.example.snapbuy.fileprovider",
            photoFile
        )
        photoUri?.let { uri ->
            cameraLauncher.launch(uri)
        }
    }

    private fun registerLaunchers() {
        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                photoUri?.let { uri ->
                    try {
                        val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                        selectedImageBitmap = bitmap

                        // Display the captured image
                        binding.galleryImageView.setImageBitmap(bitmap)
                        binding.galleryImageView.visibility = android.view.View.VISIBLE

                        // Clear search text and results
                        adapter.updateProducts(emptyList())
                        binding.searchEditText.setText("")

                        Toast.makeText(this, "Photo captured! Click search to detect objects", Toast.LENGTH_LONG).show()

                    } catch (e: Exception) {
                        Log.e("CameraCapture", "Error loading captured image", e)
                        Toast.makeText(this, "Error loading captured image", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Failed to capture photo", Toast.LENGTH_SHORT).show()
            }
        }

        galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.let { uri ->
                    binding.progressIndicator.visibility = android.view.View.VISIBLE

                    try {
                        val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                        selectedImageBitmap = bitmap
                        binding.galleryImageView.setImageBitmap(bitmap)
                        binding.galleryImageView.visibility = android.view.View.VISIBLE
                        binding.progressIndicator.visibility = android.view.View.GONE

                        Toast.makeText(this, "Image selected! Click search to detect objects", Toast.LENGTH_LONG).show()

                        adapter.updateProducts(emptyList())
                        binding.searchEditText.setText("")

                    } catch (e: Exception) {
                        binding.progressIndicator.visibility = android.view.View.GONE
                        Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show()
                    }
                } ?: run {
                    binding.progressIndicator.visibility = android.view.View.GONE
                    Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun searchProductsByText(query: String) {
        val filteredProducts = dummyProducts.filter { product ->
            product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true) ||
                    product.keywords.any { it.contains(query, ignoreCase = true) }
        }
        adapter.updateProducts(convertToModelProducts(filteredProducts))
    }

    private fun performRealImageSearch(bitmap: Bitmap) {
        binding.progressIndicator.visibility = android.view.View.VISIBLE

        val image = InputImage.fromBitmap(bitmap, 0)

        // Enhanced ML Kit options for better detection
        val options = ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.5f) // Lowered threshold for better detection
            .build()
        val labeler = ImageLabeling.getClient(options)

        labeler.process(image)
            .addOnSuccessListener { labels ->
                val detectedObjects = labels.map { it.text.lowercase() }.take(10) // Increased to top 10
                val confidenceScores = labels.map { "${it.text} (${(it.confidence * 100).toInt()}%)" }

                Log.d("ImageDetection", "Detected: $detectedObjects")
                Log.d("ImageDetection", "With confidence: $confidenceScores")

                if (detectedObjects.isNotEmpty()) {
                    val matchingProducts = findProductsByDetectedObjects(detectedObjects)

                    if (matchingProducts.isNotEmpty()) {
                        adapter.updateProducts(convertToModelProducts(matchingProducts))
                        Toast.makeText(
                            this,
                            "Detected: ${detectedObjects.take(3).joinToString(", ")}\nFound ${matchingProducts.size} products",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        // If no exact matches, try fuzzy matching
                        val fuzzyMatches = findProductsByFuzzyMatching(detectedObjects)
                        if (fuzzyMatches.isNotEmpty()) {
                            adapter.updateProducts(convertToModelProducts(fuzzyMatches))
                            Toast.makeText(
                                this,
                                "Found ${fuzzyMatches.size} related products for: ${detectedObjects.take(3).joinToString(", ")}",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            adapter.updateProducts(emptyList())
                            Toast.makeText(
                                this,
                                "Detected: ${detectedObjects.take(3).joinToString(", ")}\nNo matching products found. Try a different angle or search manually.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } else {
                    adapter.updateProducts(emptyList())
                    Toast.makeText(this, "Could not detect any objects. Try a clearer image or better lighting.", Toast.LENGTH_LONG).show()
                }

                binding.progressIndicator.visibility = android.view.View.GONE
            }
            .addOnFailureListener { e ->
                Log.e("ImageDetection", "Object detection failed", e)
                binding.progressIndicator.visibility = android.view.View.GONE
                Toast.makeText(this, "Object detection failed. Please try again.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun findProductsByDetectedObjects(detectedObjects: List<String>): List<Product> {
        return dummyProducts.filter { product ->
            detectedObjects.any { detectedObject ->
                product.keywords.any { keyword ->
                    keyword.contains(detectedObject, ignoreCase = true) ||
                            detectedObject.contains(keyword, ignoreCase = true) ||
                            areSynonyms(keyword, detectedObject)
                }
            }
        }.sortedByDescending { product ->
            detectedObjects.sumOf { detectedObject ->
                product.keywords.count { keyword ->
                    keyword.contains(detectedObject, ignoreCase = true) ||
                            detectedObject.contains(keyword, ignoreCase = true) ||
                            areSynonyms(keyword, detectedObject)
                }
            }
        }
    }

    private fun findProductsByFuzzyMatching(detectedObjects: List<String>): List<Product> {
        return dummyProducts.filter { product ->
            detectedObjects.any { detectedObject ->
                product.keywords.any { keyword ->
                    // More lenient matching
                    keyword.lowercase().contains(detectedObject.take(4)) ||
                            detectedObject.contains(keyword.lowercase().take(4)) ||
                            calculateSimilarity(keyword.lowercase(), detectedObject) > 0.6
                }
            }
        }.take(3) // Limit fuzzy matches
    }

    private fun calculateSimilarity(str1: String, str2: String): Double {
        val longer = if (str1.length > str2.length) str1 else str2
        val shorter = if (str1.length > str2.length) str2 else str1

        if (longer.length == 0) return 1.0

        val editDistance = levenshteinDistance(longer, shorter)
        return (longer.length - editDistance) / longer.length.toDouble()
    }

    private fun levenshteinDistance(str1: String, str2: String): Int {
        val dp = Array(str1.length + 1) { IntArray(str2.length + 1) }

        for (i in 0..str1.length) dp[i][0] = i
        for (j in 0..str2.length) dp[0][j] = j

        for (i in 1..str1.length) {
            for (j in 1..str2.length) {
                val cost = if (str1[i - 1] == str2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }

        return dp[str1.length][str2.length]
    }

    private fun areSynonyms(keyword: String, detectedObject: String): Boolean {
        val synonymMap = mapOf(
            "phone" to listOf("mobile phone", "smartphone", "cellular phone", "cell phone", "mobile", "device"),
            "smartphone" to listOf("mobile phone", "phone", "cellular phone", "cell phone", "mobile", "device"),
            "mobile phone" to listOf("phone", "smartphone", "cellular phone", "cell phone", "mobile", "device"),
            "laptop" to listOf("computer", "notebook", "personal computer", "pc", "macbook"),
            "computer" to listOf("laptop", "personal computer", "pc", "notebook", "macbook"),
            "glasses" to listOf("sunglasses", "eyewear", "spectacles", "shades"),
            "sunglasses" to listOf("glasses", "eyewear", "shades", "aviator"),
            "shoe" to listOf("footwear", "sneaker", "boot", "trainer", "running shoe"),
            "footwear" to listOf("shoe", "sneaker", "boot", "trainer", "running shoe"),
            "watch" to listOf("timepiece", "smartwatch", "wristwatch", "apple watch"),
            "smartwatch" to listOf("watch", "wearable", "fitness tracker", "apple watch"),
            "camera" to listOf("photography equipment", "dslr", "mirrorless", "canon", "video camera"),
            "headphones" to listOf("audio equipment", "earphones", "headset", "audio", "sony")
        )

        val keywordLower = keyword.lowercase()
        val detectedLower = detectedObject.lowercase()

        return synonymMap[keywordLower]?.contains(detectedLower) == true ||
                synonymMap[detectedLower]?.contains(keywordLower) == true
    }

    private fun convertToModelProducts(localProducts: List<Product>): List<ModelProduct> {
        return localProducts.map { local ->
            ModelProduct(
                id = local.id,
                title = local.name,
                price = local.price,
                description = local.description,
                category = local.category,
                imageUrl = local.imageUrl,
                discount = local.discount.toDouble(),
                color = ""
            )
        }
    }
}