package com.example.flo.network

import com.example.flo.model.network.*
import com.example.flo.network.AuthService
import com.example.flo.network.dto.LoginData
import com.example.flo.network.dto.LoginRequest

class AuthRepository(private val service: AuthService) {

    suspend fun login(req: LoginRequest): Result<LoginData> {
        return try {
            val response = service.login(req)

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.data != null) {
                    Result.success(body.data!!)
                } else {
                    Result.failure(Exception("응답 데이터가 비어 있습니다."))
                }
            } else {
                Result.failure(Exception("HTTP ${response.code()} : ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signup(req: SignUpRequest): Result<Unit> {
        return try {
            val response = service.signUp(req)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("회원가입 실패: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}