package com.example.flo.model.network

data class SignUpRequest(
    val email: String,
    val password: String,
    val nickname: String
)