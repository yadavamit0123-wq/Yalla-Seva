package com.yallaseva.models_api.search

import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails

data class ProviderSearchSettingRes(
    val status_code: Int,
    val message: String?,
    val data: ProviderSearchSettingData?
)

data class ProviderSearchSettingData(
    val radiusKm: Double?,
    val providerLimit: Double?,
    val searchCharge: Double?
)

data class ProviderSearchReq(
    val requestId: String,
    val categoryId: String,
    val lat: Double,
    val long: Double,
    val area: String
)

data class ProviderSearchRes(
    val status_code: Int,
    val message: String?,
    val data: ProviderSearchData?
)

data class ProviderSearchData(
    val searchId: String?,
    val charge: Double?,
    val balance: Double?,
    val lowBalance: Boolean?,
    val result: ArrayList<ProviderDetails>?
)

data class ProviderConnectReq(
    val searchId: String,
    val providerId: String,
    val confirmHighUsage: Boolean = false
)

data class ProviderConnectRes(
    val status_code: Int,
    val message: String?,
    val data: ProviderConnectData?
)

data class ProviderConnectData(
    val leadId: String?,
    val mobile: String?,
    val lowBalance: Boolean?,
    val warning: Boolean? = null,
    val message: String? = null,
    val connectCharge: Double? = null
)

data class SearchHistoryRes(
    val status_code: Int,
    val message: String?,
    val data: SearchHistoryData?
)

data class SearchHistoryData(
    val searches: ArrayList<SearchHistoryRow>?,
    val contacts: ArrayList<ContactHistoryRow>?
)

data class SearchHistoryRow(
    val id: String?,
    val categoryName: String?,
    val area: String?,
    val charge: Double?,
    val chargeType: String? = null,
    val createdAt: String?,
    val providers: ArrayList<SearchProviderRow>?
)

data class SearchProviderRow(
    val id: String?,
    val name: String?,
    val mobile: String?
)

data class ContactHistoryRow(
    val providerName: String?,
    val mobile: String?,
    val leadId: String?,
    val area: String?,
    val createdAt: String?
)
