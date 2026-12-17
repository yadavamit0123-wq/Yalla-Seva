package com.yallaseva.models_api.auth.credentials.res

data class GetCredentialsRes(
    val `data`: CredData,
    val message: String,
    val status_code: Int
)