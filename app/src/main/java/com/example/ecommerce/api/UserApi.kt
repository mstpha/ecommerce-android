package com.example.ecommerce.api

import retrofit2.http.*

data class UpdateUserRequest(
    val full_name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val password: String? = null
)

data class UserResponse(
    val success: Boolean,
    val data: User?,
    val message: String?
)

interface UserApi {
    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") userId: String,
        @Header("Authorization") token: String
    ): UserResponse

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") userId: String,
        @Body request: UpdateUserRequest,
        @Header("Authorization") token: String
    ): UserResponse

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") userId: String,
        @Header("Authorization") token: String
    ): UserResponse
}