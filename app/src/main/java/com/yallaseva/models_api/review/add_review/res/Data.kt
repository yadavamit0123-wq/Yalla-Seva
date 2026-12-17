package com.yallaseva.models_api.review.add_review.res

data class Data(
    val __v: Int,
    val _id: String,
    val categoryId: String,
    val createdAt: String,
    val rating: Int,
    val review: String,
    val service_provider: String,
    val updatedAt: String,
    val userId: String
)