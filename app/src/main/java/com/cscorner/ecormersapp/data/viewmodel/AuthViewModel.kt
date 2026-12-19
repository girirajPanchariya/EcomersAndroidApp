package com.cscorner.ecormersapp.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cscorner.ecormersapp.data.model.UserProfile
import com.cscorner.ecormersapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiState {
    object Idle:AuthUiState()
    object Loading:AuthUiState()
    data class Success(val profile: UserProfile):AuthUiState()
    data class Error(val message: String):AuthUiState()
    object LoggedOut:AuthUiState()

}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
): ViewModel(){

    private val _authState = MutableStateFlow<AuthUiState>(
        AuthUiState.Idle
    )
    val authState = _authState.asStateFlow()

    fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ){
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            try {
                val profile  = repository.register(
                    name,
                    email,
                    password,
                    role
                )
                _authState.value = AuthUiState.Success(profile)
            }catch (e: Exception){
                _authState.value = AuthUiState.Error(
                    e.localizedMessage ?: "Registration failed"
                )
            }
        }
    }

    fun login(email: String,
              password: String){

        if(email.isBlank() || password.isBlank()){
            _authState.value = AuthUiState.Error("Email and password are required")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading

            try {
                val profile = repository.login(
                    email.trim(),
                    password
                )
                _authState.value = AuthUiState.Success(profile)
            }catch (e: Exception){
                _authState.value = AuthUiState.Error(
                    e.localizedMessage ?:"Login faild"
                )
            }
        }

    }

    fun checkCurrentUser(): Boolean {
        return repository.currentUser != null
    }

    fun getCurrentUserProfile() {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading

            try {
                val profile = repository.getCurrentUserProfile()
                _authState.value = AuthUiState.Success(profile)

            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(
                    e.localizedMessage ?: "Unable to get user profile"
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = AuthUiState.LoggedOut
    }

    // RESET STATE
    fun resetState() {
        _authState.value = AuthUiState.Idle
    }



}