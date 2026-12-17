package com.yallaseva.models_api.bookings.all_bookings.res

data class AllBookingList(
    val _id: String,
    val bookingId: String,
    val booking_status: Int,
    val payment_status: String,
    val category_image: String,
    val category_name: String,
    val createdAt: String,
    val date: String,
    val hour: String,
    val price: Int,
    val service_provider_detail: ServiceProviderDetail,
    val userId: String
)