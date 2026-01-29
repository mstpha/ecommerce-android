package com.example.ecommerce.api

import com.example.ecommerce.api.model.Product
import com.example.ecommerce.api.model.ProductResponse
import com.example.ecommerce.api.model.SingleProductResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ProductApiService {

    @GET("products")
    suspend fun getAllProducts(): ProductResponse

    @GET("products/{productId}")
    suspend fun getProductById(@Path("productId") productId: Int): SingleProductResponse

    @POST("products")
    suspend fun addProduct(@Body product: Product): SingleProductResponse
}