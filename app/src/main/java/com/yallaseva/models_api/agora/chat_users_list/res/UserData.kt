package com.yallaseva.models_api.agora.chat_users_list.res

data class UserData(
    val _id: String,
    val bio: String,
    val countryCode: Int,
    val email: String,
    val first_name: String,
    val gender: String,
    val last_name: String,
    val mobile: Long,
    val userImg: String,
    val isVisible: Int,
    val admin_status: Int
)