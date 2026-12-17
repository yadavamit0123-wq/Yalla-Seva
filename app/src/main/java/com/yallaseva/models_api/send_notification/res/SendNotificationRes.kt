package com.yallaseva.models_api.send_notification.res

data class SendNotificationRes(
    val `data`: Data,
    val message: String,
    val status_code: Int
)