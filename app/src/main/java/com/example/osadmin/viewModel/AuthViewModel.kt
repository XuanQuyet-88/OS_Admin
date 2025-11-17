package com.example.osadmin.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.osadmin.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        object Success : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val repo = AuthRepository()
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()
    private val _adminName = MutableStateFlow<String?>("")
    val adminName = _adminName.asStateFlow()

    fun registerAdmin(email: String, password: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.registerAdmin(email, password, name)
            _authState.value = if (result.isSuccess) AuthState.Success else AuthState.Error(
                result.exceptionOrNull()?.message ?: "Registration failed"
            )
        }
    }

    fun loginAdmin(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.loginAdmin(email, password)
            if (result.isSuccess) {
                getAdminName()
                _authState.value = AuthState.Success
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Login failed"
                )
            }
        }
    }

    fun logout() {
        repo.logout()
        _adminName.value = ""
        _authState.value = AuthState.Idle
    }

    fun CoroutineScope.getAdminName() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.getAdminName()
            if (result.isSuccess) {
                _adminName.value = result.getOrNull()
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to get admin name"
                )
                _adminName.value = ""
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repo.resetPassword(email)
            _authState.value = if (result.isSuccess) AuthState.Success else AuthState.Error(
                result.exceptionOrNull()?.message ?: "Password reset failed"
            )
        }
    }
}