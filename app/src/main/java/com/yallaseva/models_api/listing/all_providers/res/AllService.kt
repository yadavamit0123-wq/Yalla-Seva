package com.yallaseva.models_api.listing.all_providers.res

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class AllService(
    val min_price: Int,
    val service_id: String,
    val service_name: String
    , val image: String
):Parcelable