package com.example.paytmupisync.data.remote

import com.example.paytmupisync.data.model.AuthResponse
import com.example.paytmupisync.data.model.CreateTransactionRequest
import com.example.paytmupisync.data.model.CreateTransactionResponse
import com.example.paytmupisync.data.model.LoginRequest
import com.example.paytmupisync.data.model.SignupRequest
import com.example.paytmupisync.data.model.SummaryResponse
import com.example.paytmupisync.data.model.TransactionsResponse
import com.example.paytmupisync.data.model.UserResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("auth/me")
    suspend fun me(): UserResponse

    @DELETE("auth/account")
    suspend fun deleteAccount()

    @POST("transactions")
    suspend fun createTransaction(@Body request: CreateTransactionRequest): CreateTransactionResponse

    @GET("transactions")
    suspend fun getTransactions(@Query("range") range: String): TransactionsResponse

    @GET("transactions/summary")
    suspend fun getSummary(@Query("range") range: String): SummaryResponse
}
