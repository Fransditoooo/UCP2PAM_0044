package com.example.ternakku.data.repository

import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.safeApiCall
import com.example.ternakku.data.session.SessionManager

class AuthRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun register(username: String, email: String, password: String): ApiResult<Unit> {
        val body = RegisterRequest(username = username, email = email, password = password)
        return when (val result = safeApiCall { api.register(body) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }

    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        val body = LoginRequest(email = email, password = password)
        return when (val result = safeApiCall { api.login(body) }) {
            is ApiResult.Success -> {
                val token = result.data.token
                if (token.isNullOrBlank()) {
                    ApiResult.Error("Token tidak diterima dari server")
                } else {
                    val user = result.data.user ?: UserDto(email = email)
                    sessionManager.save(
                        token = token,
                        username = user.username.orEmpty(),
                        email = user.email ?: email
                    )
                    ApiResult.Success(user)
                }
            }

            is ApiResult.Error -> result
        }
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn

    fun logout() = sessionManager.clear()
}
