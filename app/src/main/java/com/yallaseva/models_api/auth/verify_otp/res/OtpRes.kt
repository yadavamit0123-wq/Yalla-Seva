package com.yallaseva.models_api.auth.verify_otp.res

data class OtpRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)