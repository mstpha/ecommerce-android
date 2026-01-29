package com.example.ecommerce.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.api.model.Product
import com.example.ecommerce.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    init {
        fetchProducts()
    }
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    fun loadProductById(productId: Int) {
        viewModelScope.launch {
            try {
                val product = repository.getProductById(productId)
                _selectedProduct.value = product
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load product details"
            }
        }
    }
    fun fetchProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val productList = repository.getAllProducts()
                _products.value = productList
                if (productList.isEmpty()) {
                    _errorMessage.value = "No products available. The server might be starting up (this can take 1-2 minutes on first request)."
                }
            } catch (e: java.net.SocketTimeoutException) {
                _errorMessage.value = "Request timed out. The server might be waking up. Please try again in a moment."
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load products: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setPage(page: Int) {
        _currentPage.value = page
    }

    fun getPaginatedProducts(products: List<Product>, page: Int, pageSize: Int): List<Product> {
        val startIndex = page * pageSize
        val endIndex = minOf(startIndex + pageSize, products.size)
        return if (startIndex < products.size) {
            products.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }
    fun getProductById(productId: Int): Product? {
        return _products.value.find { it.id == productId }
    }
    fun getTotalPages(products: List<Product>, pageSize: Int): Int {
        return if (products.isEmpty()) 0 else (products.size + pageSize - 1) / pageSize
    }
}