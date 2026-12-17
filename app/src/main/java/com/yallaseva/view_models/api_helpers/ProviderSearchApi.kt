package com.yallaseva.view_models.api_helpers

import android.content.Context
import android.widget.Toast
import com.google.gson.Gson
import com.yallaseva.models_api.search.ProviderConnectReq
import com.yallaseva.models_api.search.ProviderConnectRes
import com.yallaseva.models_api.search.ProviderSearchReq
import com.yallaseva.models_api.search.ProviderSearchRes
import com.yallaseva.models_api.search.ProviderSearchSettingRes
import com.yallaseva.models_api.search.SearchHistoryRes
import com.yallaseva.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object ProviderSearchApi {
    fun setting(context: Context, token: String, callback: (ProviderSearchSettingRes?) -> Unit) {
        RetrofitBuilder.apiService.getProviderSearchSettingApi(token)
            .enqueue(object : Callback<ProviderSearchSettingRes> {
                override fun onResponse(call: Call<ProviderSearchSettingRes>, response: Response<ProviderSearchSettingRes>) {
                    if (response.isSuccessful) callback(response.body()) else callback(null)
                }
                override fun onFailure(call: Call<ProviderSearchSettingRes>, t: Throwable) {
                    callback(null)
                }
            })
    }

    fun search(context: Context, token: String, body: ProviderSearchReq, callback: (ProviderSearchRes?) -> Unit) {
        RetrofitBuilder.apiService.postProviderSearchApi(token, body)
            .enqueue(object : Callback<ProviderSearchRes> {
                override fun onResponse(call: Call<ProviderSearchRes>, response: Response<ProviderSearchRes>) {
                    if (response.isSuccessful) callback(response.body())
                    else callback(parse(response.errorBody()?.string(), ProviderSearchRes::class.java))
                }
                override fun onFailure(call: Call<ProviderSearchRes>, t: Throwable) {
                    Toast.makeText(context, "Could not search providers", Toast.LENGTH_SHORT).show()
                    callback(null)
                }
            })
    }

    fun connect(context: Context, token: String, body: ProviderConnectReq, callback: (ProviderConnectRes?) -> Unit) {
        RetrofitBuilder.apiService.postProviderConnectApi(token, body)
            .enqueue(object : Callback<ProviderConnectRes> {
                override fun onResponse(call: Call<ProviderConnectRes>, response: Response<ProviderConnectRes>) {
                    if (response.isSuccessful) callback(response.body())
                    else callback(parse(response.errorBody()?.string(), ProviderConnectRes::class.java))
                }
                override fun onFailure(call: Call<ProviderConnectRes>, t: Throwable) {
                    Toast.makeText(context, "Could not connect", Toast.LENGTH_SHORT).show()
                    callback(null)
                }
            })
    }

    fun history(context: Context, token: String, callback: (SearchHistoryRes?) -> Unit) {
        RetrofitBuilder.apiService.getSearchHistoryApi(token)
            .enqueue(object : Callback<SearchHistoryRes> {
                override fun onResponse(call: Call<SearchHistoryRes>, response: Response<SearchHistoryRes>) {
                    if (response.isSuccessful) callback(response.body()) else callback(null)
                }
                override fun onFailure(call: Call<SearchHistoryRes>, t: Throwable) {
                    Toast.makeText(context, "Could not load history", Toast.LENGTH_SHORT).show()
                    callback(null)
                }
            })
    }

    private fun <T> parse(body: String?, type: Class<T>): T? {
        if (body.isNullOrBlank()) return null
        return try { Gson().fromJson(body, type) } catch (e: Exception) { null }
    }
}
