package com.yallaseva.models_api.review.add_review.req

data class AddReviewReq(
    val categoryId: String,
    val rating: Int,
    val review: String,
    val service_provider: String
)