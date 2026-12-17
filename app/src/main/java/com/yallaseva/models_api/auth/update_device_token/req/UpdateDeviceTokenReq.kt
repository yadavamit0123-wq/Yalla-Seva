package com.yallaseva.models_api.auth.update_device_token.req

data class UpdateDeviceTokenReq(
    val deviceId: String,
    val deviceToken: String
)