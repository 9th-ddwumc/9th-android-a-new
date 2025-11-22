package com.example.flo.network

import com.example.flo.network.dto.AuthResponse
import com.example.flo.network.dto.LoginData
import com.example.flo.network.dto.LoginRequest
import com.example.flo.network.dto.SignUpData
import com.example.flo.network.dto.SignUpRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST("login")
    suspend fun login(
        @Body req: LoginRequest
    ): Response<AuthResponse<LoginData>>

    @POST("signup")
    suspend fun signUp(
        @Body req: SignUpRequest
    ): Response<AuthResponse<SignUpData>>
}