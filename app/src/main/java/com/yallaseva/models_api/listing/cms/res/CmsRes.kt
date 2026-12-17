package com.yallaseva.models_api.listing.cms.res

data class CmsRes(
    val `data`: CmsData,
    val message: String,
    val status_code: Int
)