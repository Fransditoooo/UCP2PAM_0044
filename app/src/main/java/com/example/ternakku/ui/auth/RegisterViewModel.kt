package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistered: Boolean = false
) {
    val canSubmit: Boolean
        get() = username.isNotBlank() && email.isNotBlank() &&
            password.length >= MIN_PASSWORD && confirmPassword == password && !isLoading

    companion object {
        const val MIN_PASSWORD = 8
    }
}

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) = _uiState.update {
        it.copy(username = value.filterNot { c -> c.isWhitespace() }, error = null)
    }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onConfirmPasswordChange(value: String) =
        _uiState.update { it.copy(confirmPassword = value, error = null) }

    fun register() {
        val state = _uiState.value
        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.register(
                username = state.username.trim(),
                email = state.email.trim(),
                password = state.password
            )) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isRegistered = true, password = "", confirmPassword = "")
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun onRegisteredHandled() = _uiState.update { it.copy(isRegistered = false) }

    private fun validate(state: RegisterUiState): String? = when {
        state.username.length < 3 -> "Username minimal 3 karakter"
        state.username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
        !state.email.contains("@") || !state.email.substringAfter("@").contains(".") ->
            "Format email salah"

        state.password.length < RegisterUiState.MIN_PASSWORD ->
            "Password minimal ${RegisterUiState.MIN_PASSWORD} karakter"

        state.password != state.confirmPassword -> "Konfirmasi password tidak sama"
        else -> null
    }

    companion object {
        fun factory(repository: AuthRepository) = viewModelFactory {
            initializer { RegisterViewModel(repository) }
        }
    }
}
