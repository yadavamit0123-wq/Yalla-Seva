package com.yallaseva.models_api.bookings.create_booking.req

data class CreateBookingReq(
    val address: String,
    val booking_status: Int,
    val categoryId: String,
    val date: String,
    val hour: String,
    val lat: String,
    val long: String,
    val price: String,
    val service_provider: String,
    val time: String,
    val unique_pin: String
)