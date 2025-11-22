package com.example.flo.network.dto

data class AuthResponse<T>(
    val status: Boolean,
    val code: String,
    val message: String,
    val data: T?
)