package com.yallaseva.models_api.listing.all_providers.res

data class AllProviderRes(
    val `data`: AllProviderResData,
    val message: String,
    val status_code: Int
)