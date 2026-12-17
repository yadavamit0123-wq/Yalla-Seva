package com.yallaseva.models_api.auth.profile.res

data class ProfileRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)