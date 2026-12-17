package com.yallaseva.models_api.bookings.booking_detail.res

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ServiceProvider(
    val _id: String,
    val coordinate: List<Double>,
    val countryCode: Int,
    val email: String,
    val experience: Int,
    val first_name: String,
    val last_name: String,
    val mobile: String,
    val userImg: String,
    val pinCode: String,
    val area: String,
    val town: String,
    val district: String,
    val state: String,
):Parcelable