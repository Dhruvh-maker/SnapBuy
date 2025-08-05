package com.example.snapbuy.network

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface TogetherAIService {
    @Headers("Content-Type: application/json")
    @POST("embeddings")
    suspend fun getEmbeddings(@Body request: EmbeddingRequest): EmbeddingResponse
}

data class EmbeddingRequest(
    val model: String = "text-embedding-ada-002", // Example model, adjust as needed
    val input: List<String>
)

data class EmbeddingResponse(
    @SerializedName("data") val data: List<EmbeddingData>
)

data class EmbeddingData(
    @SerializedName("embedding") val embedding: List<Double>
)

object TogetherAIClient {
    private const val API_KEY = "c06b8ec6f27f7e189ae35f39e4b82260b30096be0d3eecf8188da41ac2c07744"
    private const val BASE_URL = "https://api.together.ai/v1/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $API_KEY")
                .build()
            chain.proceed(request)
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val service: TogetherAIService = retrofit.create(TogetherAIService::class.java)
}