package com.yallaseva.models_api.bookings.change_status.req

data class ChangeBookingStatusReq(
    val id: String,
    val payment_mode: String,
    val payment_status: String,
    val transaction_amount: String,
    val transaction_id: String
)