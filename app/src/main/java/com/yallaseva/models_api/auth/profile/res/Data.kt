package com.yallaseva.models_api.auth.profile.res

data class Data(
    val _id: String,
    val countryCode: String,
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
    val profile_completed: Int,
    val userId: String,
    val userImg: String,
    val userType: Int,

    val area: String,
    val district: String,
    val pinCode: String,
    val state: String,
    val town: String,


)