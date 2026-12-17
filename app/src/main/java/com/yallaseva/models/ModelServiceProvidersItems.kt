package com.yallaseva.models

import android.graphics.drawable.Drawable

data class ModelServiceProvidersItems(
    val name: String,
    val address: String,
    val experience: Int,
    val totalReview: Int,
    val reviewAverage: Double,
    val startingCost: Double,
    val imageDrawable: Drawable?
)