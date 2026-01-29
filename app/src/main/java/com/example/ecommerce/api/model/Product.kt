package com.example.ecommerce.api.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    @SerializedName("image_count") val imageCount: Int,
    val gender: String,
    val folder: String,
    val rating: String,
    val price: String,
    val category: String,
    val availability: String,

    // Characteristics are flattened in the response
    val material: String?,
    val stone: String?,
    val finish: String?,
    val style: String?,
    val length: String?,
    val clasp: String?,
    val color: String?,
    val adjustable: String?,
    val closure: String?,
    val breathable: String?,
    val size: String?,
    val diameter: String?,
    val includes: List<String>?,

    @SerializedName("created_at") val createdAt: String?
) {
    // Helper property to get characteristics as an object if needed
    val characteristics: Characteristics
        get() = Characteristics(
            material = material ?: "",
            stone = stone ?: "",
            finish = finish ?: "",
            style = style ?: "",
            length = length ?: "",
            clasp = clasp ?: "",
            color = color,
            adjustable = adjustable,
            closure = closure,
            breathable = breathable,
            size = size,
            diameter = diameter,
            includes = includes
        )
}

data class ProductForCart(
    val id: Int,
    val name: String,
    val price: String,
    val folder: String,
    val rating: String
)
data class Characteristics(
    val material: String,
    val stone: String,
    val finish: String,
    val style: String,
    val length: String,
    val clasp: String,
    val color: String?,
    val adjustable: String?,
    val closure: String?,
    val breathable: String?,
    val size: String?,
    val diameter: String?,
    val includes: List<String>?
)

data class ProductResponse(
    val success: Boolean,
    val data: List<Product>
)

data class SingleProductResponse(
    val success: Boolean,
    val data: Product
)