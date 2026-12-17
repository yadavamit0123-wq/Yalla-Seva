package com.yallaseva.models_api.listing.all_reviews.res

data class ReviewDetail(
    val _id: String,
    val createdAt: String,
    val fname: String,
    val lname: String,
    val rating: Int,
    val review: String,
    val userImg: String
)