package com.example.paytmupisync.data.repository

import com.example.paytmupisync.data.local.SessionManager
import com.example.paytmupisync.data.model.LoginRequest
import com.example.paytmupisync.data.model.SignupRequest
import com.example.paytmupisync.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
) {
    suspend fun signup(name: String, email: String, password: String): Result<Unit> = runCatching {
        val response = apiService.signup(SignupRequest(name, email, password))
        sessionManager.saveSession(response.token, response.user.name, response.user.email)
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val response = apiService.login(LoginRequest(email, password))
        sessionManager.saveSession(response.token, response.user.name, response.user.email)
    }

    fun logout() {
        sessionManager.clear()
    }

    fun hasSession(): Boolean = sessionManager.getToken() != null

    suspend fun deleteAccount(): Result<Unit> = runCatching {
        apiService.deleteAccount()
        sessionManager.clear()
    }
}
