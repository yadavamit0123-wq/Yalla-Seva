package com.yallaseva.models_api.auth.verify_otp.res

data class Data(
    val User: User,
    val token: String
)