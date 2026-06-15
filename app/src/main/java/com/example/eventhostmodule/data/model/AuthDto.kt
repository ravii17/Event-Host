package com.example.eventhostmodule.data.model

import com.google.gson.annotations.SerializedName

data class SendOtpRequest(
    val email: String,
    val password: String
)

data class SendOtpResponse(
    val success: Boolean,
    val otp: String
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class GoogleLoginRequest(
    val email: String,
    val name: String
)

data class AuthResponse(
    val token: String,
    @SerializedName("user_id") val userId: String,
    val email: String,
    val role: String,
    @SerializedName("kyc_status") val kycStatus: String
)
