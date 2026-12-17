package com.yallaseva.models_api.listing.all_reviews.res

data class Data(
    val result: ArrayList<ReviewDetail>,
    val total_count: Int
)