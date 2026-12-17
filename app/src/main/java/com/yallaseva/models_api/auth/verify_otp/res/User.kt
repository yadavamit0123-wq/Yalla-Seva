package com.yallaseva.models_api.auth.verify_otp.res

data class User(
    val _id: String,
    val countryCode: Int,
    val deviceToken: String,

    val dob: String,
    val email: String,
    val first_name: String,

    val googleId: String,
    val isActive: Int,

    val isDeleted: Int,
    val last_name: String,

    val mobile: String,
    val profile_completed: Int,
    val userId: String,

    val userImg: String,
    val userType: Int,
    val aadhar_card:String
)