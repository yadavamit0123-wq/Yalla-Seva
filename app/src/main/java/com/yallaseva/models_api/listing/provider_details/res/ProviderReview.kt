package com.yallaseva.models_api.listing.provider_details.res

data class ProviderReview(
    val createdAt: String,
    val first_name: String,
    val last_name: String,
    val rating: Double,
    val review: String,
    val userImg: String
)