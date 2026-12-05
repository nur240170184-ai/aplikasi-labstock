package com.example.projectuas.ui.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.projectuas.data.model.User
import com.example.projectuas.data.repository.LabRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LabRepository(application)

    private val _userState = MutableLiveData<User?>()
    val userState: LiveData<User?> = _userState

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _authSuccess = MutableLiveData<Boolean>()
    val authSuccess: LiveData<Boolean> = _authSuccess

    fun checkSession() {
        val user = repository.getCurrentUserSession()
        _userState.value = user
    }

    fun login(email: String, pass: String) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()
        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            _errorMessage.value = "Email dan Kata Sandi wajib diisi"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _errorMessage.value = "Format email tidak valid"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            val result = repository.loginUser(trimmedEmail, trimmedPass)
            _loading.value = false
            result.onSuccess { user ->
                _userState.value = user
                _authSuccess.value = true
            }.onFailure { ex ->
                _errorMessage.value = ex.message ?: "Login gagal, periksa email dan password"
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()
        if (trimmedName.isBlank() || trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            _errorMessage.value = "Seluruh kolom wajib diisi"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _errorMessage.value = "Format email tidak valid"
            return
        }
        if (trimmedPass.length < 6) {
            _errorMessage.value = "Kata sandi minimal 6 karakter"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            val result = repository.registerUser(trimmedName, trimmedEmail, trimmedPass)
            _loading.value = false
            result.onSuccess { user ->
                _userState.value = user
                _authSuccess.value = true
            }.onFailure { ex ->
                _errorMessage.value = ex.message ?: "Registrasi gagal"
            }
        }
    }

    fun logout() {
        repository.logout()
        _userState.value = null
    }
}
