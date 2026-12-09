package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.session.SessionManager

/**
 * Dependency container sederhana (manual DI) supaya ViewModel tidak membuat
 * Retrofit sendiri-sendiri.
 */
class AppContainer(context: Context) {

    val sessionManager = SessionManager(context)

    private val apiService: ApiService = ApiClient.create(sessionManager)

    val authRepository = AuthRepository(apiService, sessionManager)
    val hewanRepository = HewanRepository(apiService)
}
