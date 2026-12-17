package com.yallaseva.models_api.auth.social_login.google.res

data class Data(
    val profile_completed: Int,
    val token: String,
    val userId: String,
)