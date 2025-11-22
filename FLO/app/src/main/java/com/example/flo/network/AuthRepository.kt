package com.example.flo.network

import com.example.flo.network.dto.LoginData
import com.example.flo.network.dto.LoginRequest
import com.example.flo.network.dto.SignUpData
import com.example.flo.network.dto.SignUpRequest

class AuthRepository {

    private val service = NetworkManager.authService

    suspend fun login(req: LoginRequest): Result<LoginData> {
        return try {
            val response = service.login(req)

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body?.message ?: "응답 데이터 비어 있음"))
                }
            } else {
                Result.failure(Exception("HTTP ${response.code()} : ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(req: SignUpRequest): Result<SignUpData> {
        return try {
            val response = service.signUp(req)

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.data != null) {
                    Result.success(body.data!!)
                } else {
                    Result.failure(Exception("응답 데이터가 비어 있음"))
                }
            } else {
                Result.failure(Exception("회원가입 실패: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}