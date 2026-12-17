package com.yallaseva.models_api.auth.change.verify_email.res

data class VerifyEmailRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)