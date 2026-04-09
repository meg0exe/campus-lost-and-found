package com.campuslostandfound.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campuslostandfound.data.model.User
import com.campuslostandfound.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(authRepository.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            val id = authRepository.currentUserId() ?: return@launch
            _currentUser.value = authRepository.getUserProfile(id)
        }
    }

    fun login(context: android.content.Context, email: String, password: String, staySignedIn: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.login(email, password)
            if (result.isSuccess) {
                _isLoggedIn.value = true
                if (staySignedIn) authRepository.saveCredentials(context, email, password)
                else authRepository.clearCredentials(context)
                loadCurrentUser()
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Login failed"
            }
            _isLoading.value = false
        }
    }

    fun register(context: android.content.Context, email: String, password: String, name: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.register(email, password, name)
            if (result.isSuccess) {
                _isLoggedIn.value = true
                authRepository.saveCredentials(context, email, password) // Always save on register
                loadCurrentUser()
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Registration failed"
            }
            _isLoading.value = false
        }
    }

    fun logout(context: android.content.Context, onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            authRepository.clearCredentials(context)
            _isLoggedIn.value = false
            _currentUser.value = null
            onDone()
        }
    }

    fun getSavedEmail(context: android.content.Context): String? = authRepository.getSavedEmail(context)
    fun getSavedPassword(context: android.content.Context): String? = authRepository.getSavedPassword(context)

    fun clearError() { _error.value = null }
}
