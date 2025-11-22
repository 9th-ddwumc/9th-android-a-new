package com.example.flo.network.dto

data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String
)