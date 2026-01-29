package com.example.ecommerce.api

import retrofit2.http.*

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val phone: String = "",
    val address: String = ""
)

data class User(
    val id: String,
    val full_name: String,
    val email: String,
    val phone: String?,
    val address: String?,
    val created_at: String?
)

data class AuthResponse(
    val success: Boolean,
    val data: AuthData?,
    val message: String?
)

data class AuthData(
    val user: User,
    val token: String
)

interface AuthApi {
    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("users")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") userId: String,
        @Header("Authorization") token: String
    ): AuthResponse
}