package com.yallaseva.models_api.listing.all_providers.res

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProviderDetails(
    val Experience: Int,
    val _id: String,
    val allServices: ArrayList<AllService>,
    val area: String,
    val coordinates: List<Double>,
    val countryCode: Int,
    val distance: Double,
    val district: String,
    val email: String,
    val first_name: String,
    val gender: String,
    val isVisible: Int,
    val last_name: String,
    val min_price: Int,
    val mobile: String,
    val pinCode: String,
    val service_id: String,
    val service_name: String,
    val state: String,
    val town: String,
    val userId: String,
    val userImg: String,
    val userType: Int,
    val review_count:String,
    val avg_rating: String
):Parcelable