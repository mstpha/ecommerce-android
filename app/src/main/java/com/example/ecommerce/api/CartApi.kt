package com.example.ecommerce.api

import com.example.ecommerce.api.model.Product
import com.example.ecommerce.api.model.ProductForCart
import retrofit2.http.*

data class CartItemRequest(
    val product: ProductForCart,
    val quantity: Int
)

data class UpdateCartQuantityRequest(
    val quantity: Int
)

data class CartItemResponse(
    val success: Boolean,
    val data: BackendCartItem?,
    val message: String?
)

data class CartListResponse(
    val success: Boolean,
    val data: List<BackendCartItem>?,
    val message: String?
)

data class BackendCartItem(
    val user_id: String,
    val product_id: Int,
    val product_name: String,
    val price: String,
    val quantity: Int,
    val folder: String,
    val rating: String,
    val created_at: String?
)

data class ClearCartResponse(
    val success: Boolean,
    val message: String?
)

interface CartApi {
    @GET("cart/{userId}")
    suspend fun getUserCart(
        @Path("userId") userId: String,
        @Header("Authorization") token: String
    ): CartListResponse

    @POST("cart/{userId}")
    suspend fun addToCart(
        @Path("userId") userId: String,
        @Body request: CartItemRequest,
        @Header("Authorization") token: String
    ): CartItemResponse

    @PUT("cart/{userId}/{productId}")
    suspend fun updateCartItem(
        @Path("userId") userId: String,
        @Path("productId") productId: Int,
        @Body request: UpdateCartQuantityRequest,
        @Header("Authorization") token: String
    ): CartItemResponse

    @DELETE("cart/{userId}/{productId}")
    suspend fun removeFromCart(
        @Path("userId") userId: String,
        @Path("productId") productId: Int,
        @Header("Authorization") token: String
    ): ClearCartResponse

    @DELETE("cart/{userId}")
    suspend fun clearCart(
        @Path("userId") userId: String,
        @Header("Authorization") token: String
    ): ClearCartResponse
}