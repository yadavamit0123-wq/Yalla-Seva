package com.yallaseva.models_api.auth.social_login.google.res

data class GoogleLoginRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)