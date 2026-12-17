package com.yallaseva.models_api.bookings.capture_payment.req

data class CapturePaymentReq(
    val order_id: String,
    val payment_id: String,
    val signature: String,
    val amount: String
)