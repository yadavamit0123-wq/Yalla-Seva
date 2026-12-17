package com.yallaseva.models_api.listing.provider_details.res

data class ProffesionDetail(
    val _id: String,
    val bio: String,
    val category: ArrayList<Category>,
    val experience: Int,
    val pictures: ArrayList<Picture>,
    val rating: Double
)