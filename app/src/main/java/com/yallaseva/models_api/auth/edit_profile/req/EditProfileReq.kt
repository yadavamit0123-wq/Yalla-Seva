package com.yallaseva.models_api.auth.edit_profile.req

data class EditProfileReq(
    val countryCode: String,
    val dob: String,
    val email: String,
    val first_name: String,
    val gender: String,
    val last_name: String,
    val lat: Double,
    val long: Double,
    val cityName:String,
    val mobile: String,
    val userImg: String,

    val pinCode: String,
    val district: String,
    val area: String,
    val state: String,
    val town: String,
)