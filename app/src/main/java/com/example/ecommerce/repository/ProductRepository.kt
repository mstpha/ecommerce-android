package com.example.ecommerce.repository

import com.example.ecommerce.api.RetrofitInstance
import com.example.ecommerce.api.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductRepository {

    private val api = RetrofitInstance.productApi

    suspend fun getAllProducts(): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getAllProducts()
                if (response.success) {
                    response.data
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    suspend fun getProductById(productId: Int): Product? {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getProductById(productId)
                if (response.success) {
                    response.data
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun addProduct(product: Product): Product? {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.addProduct(product)
                if (response.success) {
                    response.data
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}