package com.example.eventhostmodule.network

import com.example.eventhostmodule.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface BuyerAuthService {

    @POST("auth/buyer/register/send-otp")
    suspend fun sendOtp(
        @Body request: SendOtpRequest
    ): Response<SendOtpResponse>

    @POST("auth/buyer/register/verify-otp")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<AuthResponse>

    @POST("auth/buyer/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/buyer/google")
    suspend fun googleLogin(
        @Body request: GoogleLoginRequest
    ): Response<AuthResponse>
}
