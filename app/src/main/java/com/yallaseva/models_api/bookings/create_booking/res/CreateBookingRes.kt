package com.yallaseva.models_api.bookings.create_booking.res

data class CreateBookingRes(
    val `data`: CreateBookingResData,
    val message: String,
    val status_code: Int
)