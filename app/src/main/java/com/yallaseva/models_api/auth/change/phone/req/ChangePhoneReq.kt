package com.yallaseva.models_api.auth.change.phone.req

data class ChangePhoneReq(
    val countryCode: String,
    val mobile: String
)