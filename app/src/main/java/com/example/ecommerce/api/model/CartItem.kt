package com.example.ecommerce.api.model

import com.example.ecommerce.api.model.Product

data class CartItem(
    val product: Product,
    val quantity: Int = 1
) {
    val totalPrice: Double
        get() = product.price.toDouble() * quantity
}