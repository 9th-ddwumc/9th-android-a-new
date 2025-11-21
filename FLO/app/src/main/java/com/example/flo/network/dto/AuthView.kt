package com.example.flo.network

interface AuthView {
    fun onLoginSuccess(memberId: Int, accessToken: String, name: String)
    fun onLoginFailure(message: String)

    fun onSignUpSuccess()
    fun onSignUpFailure(message: String)
}