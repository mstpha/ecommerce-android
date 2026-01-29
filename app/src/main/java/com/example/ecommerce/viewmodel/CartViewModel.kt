package com.example.ecommerce.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.api.CartItemRequest
import com.example.ecommerce.api.RetrofitInstance
import com.example.ecommerce.api.UpdateCartQuantityRequest
import com.example.ecommerce.api.UserPreferences
import com.example.ecommerce.api.model.CartItem
import com.example.ecommerce.api.model.Product
import com.example.ecommerce.api.model.ProductForCart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)
    private val cartApi = RetrofitInstance.cartApi
    private val productApi = RetrofitInstance.productApi

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    private val _cartItemCount = MutableStateFlow(0)
    val cartItemCount: StateFlow<Int> = _cartItemCount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()


    fun loadCart() {
        val userId = userPreferences.getUser()?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = cartApi.getUserCart(userId, token)
                android.util.Log.d("CartViewModel", "Backend cart response: ${response.data}")

                if (response.success && response.data != null) {
                    val cartItems = mutableListOf<CartItem>()

                    for (backendItem in response.data) {
                        try {
                            val productResponse = productApi.getProductById(backendItem.product_id)
                            if (productResponse.success && productResponse.data != null) {
                                cartItems.add(
                                    CartItem(
                                        product = productResponse.data,
                                        quantity = backendItem.quantity
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            // Log the error but don't lose the entire cart
                            android.util.Log.e("CartViewModel", "Failed to fetch product ${backendItem.product_id}", e)
                            continue
                        }
                    }

                    // Only update if we successfully loaded items
                    _cartItems.value = cartItems
                    updateCartTotals()
                } else {
                    _errorMessage.value = response.message ?: "Failed to load cart"
                    // DON'T clear cart on error - keep existing data
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                // Keep local cart data on error - DON'T clear it
                android.util.Log.e("CartViewModel", "Failed to load cart", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToCart(product: Product) {
        val userId = userPreferences.getUser()?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return
        android.util.Log.d("CartViewModel", "Adding product ${product.id} for user $userId")

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Update local state optimistically
                val currentItems = _cartItems.value.toMutableList()
                val existingItemIndex = currentItems.indexOfFirst { it.product.id == product.id }

                if (existingItemIndex != -1) {
                    val existingItem = currentItems[existingItemIndex]
                    currentItems[existingItemIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
                } else {
                    currentItems.add(CartItem(product, 1))
                }
                android.util.Log.d("CartViewModel", "Converted cart items: $cartItems")

                _cartItems.value = currentItems
                updateCartTotals()
                android.util.Log.d("CartViewModel", "Sending to backend - Product: id=${product.id}, name=${product.name}, price=${product.price}, folder=${product.folder}, rating=${product.rating}")

                // Sync with backend
                val productForCart = ProductForCart(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    folder = product.folder,
                    rating = product.rating
                )

                val response = cartApi.addToCart(
                    userId,
                    CartItemRequest(productForCart, 1),
                    token
                )
                android.util.Log.d("CartViewModel", "Add to cart response: success=${response.success}, message=${response.message}, data=${response.data}")

                if (!response.success) {

                    _errorMessage.value = response.message
                    // Revert optimistic update on failure
                    loadCart()
                } else {
                    android.util.Log.d("CartViewModel", "Successfully added to backend cart")
                }
            } catch (e: Exception) {
                android.util.Log.e("CartViewModel", "Error adding to cart", e)

                _errorMessage.value = "Network error: ${e.message}"
                // Revert optimistic update on error
                loadCart()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeFromCart(productId: Int) {
        val userId = userPreferences.getUser()?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Update local state optimistically
                val previousItems = _cartItems.value
                _cartItems.value = _cartItems.value.filter { it.product.id != productId }
                updateCartTotals()

                // Sync with backend
                val response = cartApi.removeFromCart(userId, productId, token)

                if (!response.success) {
                    _errorMessage.value = response.message
                    // Revert optimistic update on failure
                    _cartItems.value = previousItems
                    updateCartTotals()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                // Revert will happen on next loadCart
                loadCart()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateQuantity(productId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }

        val userId = userPreferences.getUser()?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Update local state optimistically
                val currentItems = _cartItems.value.toMutableList()
                val itemIndex = currentItems.indexOfFirst { it.product.id == productId }

                if (itemIndex != -1) {
                    val previousQuantity = currentItems[itemIndex].quantity
                    currentItems[itemIndex] = currentItems[itemIndex].copy(quantity = newQuantity)
                    _cartItems.value = currentItems
                    updateCartTotals()

                    // Sync with backend
                    val response = cartApi.updateCartItem(
                        userId,
                        productId,
                        UpdateCartQuantityRequest(newQuantity),
                        token
                    )

                    if (!response.success) {
                        _errorMessage.value = response.message
                        // Revert optimistic update on failure
                        currentItems[itemIndex] = currentItems[itemIndex].copy(quantity = previousQuantity)
                        _cartItems.value = currentItems
                        updateCartTotals()
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                // Revert will happen on next loadCart
                loadCart()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearCart() {
        val userId = userPreferences.getUser()?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // Update local state optimistically
                val previousItems = _cartItems.value
                _cartItems.value = emptyList()
                updateCartTotals()

                // Sync with backend
                val response = cartApi.clearCart(userId, token)

                if (!response.success) {
                    _errorMessage.value = response.message
                    // Revert optimistic update on failure
                    _cartItems.value = previousItems
                    updateCartTotals()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                // Revert will happen on next loadCart
                loadCart()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun updateCartTotals() {
        val items = _cartItems.value
        _totalPrice.value = items.sumOf { it.totalPrice }
        _cartItemCount.value = items.sumOf { it.quantity }
    }

    fun isProductInCart(productId: Int): Boolean {
        return _cartItems.value.any { it.product.id == productId }
    }

    fun getProductQuantityInCart(productId: Int): Int {
        return _cartItems.value.find { it.product.id == productId }?.quantity ?: 0
    }

    fun clearError() {
        _errorMessage.value = null
    }
}