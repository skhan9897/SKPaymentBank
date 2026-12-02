package com.bank.skpaymentbank.api

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val username: String,
    val role: String,
    val customerNumber: String?,
    val fullName: String?,
    val accountNumber: String?,
    val ifsc: String?
)

data class AccountSummaryResponse(
    val accountNumber: String,
    val ifsc: String,
    val accountType: String,
    val availableBalance: Double,
    val ledgerBalance: Double,
    val currency: String,
    val status: String,
    val bankName: String
)

data class TransferRequest(
    val toAccountNumber: String,
    val toIfsc: String?,
    val counterpartyName: String,
    val amount: Double,
    val remarks: String?,
    val transferType: String,
    val idempotencyKey: String
)

data class TransferResponse(
    val status: String,
    val transactionRef: String,
    val rrn: String,
    val amount: Double,
    val balanceAfter: Double,
    val message: String
)

data class TransactionResponse(
    val transactionRef: String,
    val amount: Double,
    val transactionType: String,
    val status: String,
    val remarks: String?,
    val externalCounterpartyName: String?,
    val createdAt: String
)

data class MaintenanceResponse(
    val maintenance: Boolean,
    val message: String
)

interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body req: LoginRequest): Response<LoginResponse>

    @GET("api/v1/accounts/summary")
    suspend fun getAccountSummary(@Header("Authorization") token: String): Response<AccountSummaryResponse>

    @POST("api/v1/transactions/transfer")
    suspend fun transfer(
        @Header("Authorization") token: String,
        @Body req: TransferRequest
    ): Response<TransferResponse>

    @GET("api/v1/transactions/history")
    suspend fun getTransactions(@Header("Authorization") token: String): Response<List<TransactionResponse>>

    @GET("api/v1/maintenance/status")
    suspend fun getMaintenanceStatus(): Response<MaintenanceResponse>

    companion object {
        private const val BASE_URL = "https://skpaymentbank.onrender.com/" // Production Render backend URL

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
