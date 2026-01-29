package com.example.ecommerce.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.api.LoginRequest
import com.example.ecommerce.api.RegisterRequest
import com.example.ecommerce.api.RetrofitInstance
import com.example.ecommerce.api.UpdateUserRequest
import com.example.ecommerce.api.User
import com.example.ecommerce.api.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)
    private val authApi = RetrofitInstance.authApi
    private val userApi = RetrofitInstance.userApi

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(userPreferences.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow(userPreferences.getUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = authApi.login(LoginRequest(email, password))
                if (response.success && response.data != null) {
                    userPreferences.saveAuthData(response.data.token, response.data.user)
                    _currentUser.value = response.data.user
                    _isLoggedIn.value = true
                    onSuccess()
                } else {
                    _errorMessage.value = response.message ?: "Login failed"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String = "",
        address: String = "",
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = authApi.register(
                    RegisterRequest(fullName, email, password, phone, address)
                )
                if (response.success && response.data != null) {
                    userPreferences.saveAuthData(response.data.token, response.data.user)
                    _currentUser.value = response.data.user
                    _isLoggedIn.value = true
                    onSuccess()
                } else {
                    _errorMessage.value = response.message ?: "Registration failed"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateUserProfile(
        phone: String? = null,
        address: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        val userId = _currentUser.value?.id ?: return
        val token = userPreferences.getAuthHeader() ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = userApi.updateUser(
                    userId,
                    UpdateUserRequest(phone = phone, address = address),
                    token
                )
                if (response.success && response.data != null) {
                    // Update local storage
                    val currentToken = userPreferences.getToken() ?: ""
                    userPreferences.saveAuthData(currentToken, response.data)
                    _currentUser.value = response.data
                    onSuccess()
                } else {
                    _errorMessage.value = response.message ?: "Update failed"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        userPreferences.clearAuthData()
        _currentUser.value = null
        _isLoggedIn.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun getAuthToken(): String? = userPreferences.getToken()

    fun getUserId(): String? = _currentUser.value?.id
}