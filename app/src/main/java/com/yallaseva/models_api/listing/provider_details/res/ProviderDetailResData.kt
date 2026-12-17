package com.yallaseva.models_api.listing.provider_details.res

data class ProviderDetailResData(
    val _id: String,
    val aadhar_card: String,
    val countryCode: Int,
    val deviceToken: String,
    val dob: String,
    val email: String,
    val first_name: String,
    val gender: String,
    val googleId: String,
    val isActive: Int,
    val isDeleted: Int,
    val last_name: String,
    val location: Location,
    val mobile: Long,
    val proffesion_detail: ProffesionDetail,
    val profile_completed: Int,
    val provider_reviews: ArrayList<ProviderReview>,
    val review_count: ArrayList<ReviewCount>,
    val total_review: Int,
    val userId: String,
    val userImg: String,
    val userType: Int
)