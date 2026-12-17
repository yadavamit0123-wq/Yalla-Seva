package com.yallaseva.models_api.listing.provider_details.res

data class ProviderDetailRes(
    val `data`: ProviderDetailResData,
    val message: String,
    val status_code: Int
)