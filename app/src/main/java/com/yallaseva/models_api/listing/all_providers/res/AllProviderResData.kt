package com.yallaseva.models_api.listing.all_providers.res

data class AllProviderResData(
    val count: Int,
    val limit: Int,
    val page: Int,
    val result: ArrayList<ProviderDetails>,
    val search: String
)