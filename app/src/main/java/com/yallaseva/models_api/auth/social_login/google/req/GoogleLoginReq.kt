package com.yallaseva.models_api.auth.social_login.google.req

data class GoogleLoginReq(
    val email: String,
    val socialId: String,
    val userType: Int
)