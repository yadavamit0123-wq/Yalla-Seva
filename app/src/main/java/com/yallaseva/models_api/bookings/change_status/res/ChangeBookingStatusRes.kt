package com.yallaseva.models_api.bookings.change_status.res

data class ChangeBookingStatusRes(
    val `data`: BookingData,
    val message: String,
    val status_code: Int
)