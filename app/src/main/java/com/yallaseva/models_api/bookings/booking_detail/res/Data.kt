package com.yallaseva.models_api.bookings.booking_detail.res

data class Data(
    val _id: String,
    val bookingId: String,
    val booking_status: Int,
    val categoryId: String,
    val category_image: String,
    val category_name: String,
    val date: String,
    val hour: String,
    val lat: Double,
    val long: Double,
    val pin: Int,
    val price: Int,
    val service_provider: ServiceProvider,
    val time: String
)