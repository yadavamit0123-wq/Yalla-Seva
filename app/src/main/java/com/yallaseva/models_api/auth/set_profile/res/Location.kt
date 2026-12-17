package com.yallaseva.models_api.auth.set_profile.res

data class Location(
    val coordinates: List<Double>,
    val type: String
)