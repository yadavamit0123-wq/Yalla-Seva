package com.yallaseva.models_api.error.res

data class ErrorRes(
    val `data`: ErrorData,
    val message: String,
    val status_code: Int
)