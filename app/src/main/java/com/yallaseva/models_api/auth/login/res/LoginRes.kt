package com.yallaseva.models_api.auth.login.res

data class LoginRes(
    val `data`: LoginResData,
    val message: String,
    val status_code: Int
)