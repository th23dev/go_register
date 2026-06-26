package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.UserRole
import com.example.myapplication.data.repository.UserRepository
import com.example.myapplication.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    val currentUser = sessionManager.currentUser

    init {
        createInitialAdmin()
        createInitialOperator()
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            val user = userRepository.getUserByUsername(username)
            if (user != null && user.passwordHash == password) { // Simple check for now
                sessionManager.login(user)
                _loginState.value = LoginState.Success
            } else {
                _loginState.value = LoginState.Error("Usuário ou senha inválidos")
            }
        }
    }

    fun logout() {
        sessionManager.logout()
        _loginState.value = LoginState.Idle
    }
    
    fun createInitialAdmin() {
        viewModelScope.launch {
            val admin = userRepository.getUserByUsername("admin")
            if (admin == null) {
                userRepository.insertUser(
                    User(
                        username = "admin",
                        passwordHash = "admin",
                        role = UserRole.ADMIN
                    )
                )
            }
        }
    }

    fun createInitialOperator() {
        viewModelScope.launch {
            val operator = userRepository.getUserByUsername("funcionario")
            if (operator == null) {
                userRepository.insertUser(
                    User(
                        username = "funcionario",
                        passwordHash = "123",
                        role = UserRole.OPERATOR
                    )
                )
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
