package com.example.ternakku.data.remote

import com.example.ternakku.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menambahkan header Authorization: Bearer <token> ke setiap request setelah
 * user login, dan menandai sesi berakhir bila server menolak token.
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.token

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)

        val isAuthEndpoint = request.url.encodedPath.contains("/auth/")
        if (!isAuthEndpoint &&
            (response.code == 401 || response.code == 403) &&
            sessionManager.isLoggedIn
        ) {
            sessionManager.markExpired()
        }

        return response
    }
}
