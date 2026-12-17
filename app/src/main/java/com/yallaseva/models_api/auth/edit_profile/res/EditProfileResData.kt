package com.yallaseva.models_api.auth.edit_profile.res

data class EditProfileResData(
    val __v: Int,
    val _id: String,
    val countryCode: Int,
    val createdAt: String,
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
    val mobile: String,
    val profile_completed: Int = 1,
    val updatedAt: String,
    val userId: String,
    val userImg: String,
    val userType: Int
)