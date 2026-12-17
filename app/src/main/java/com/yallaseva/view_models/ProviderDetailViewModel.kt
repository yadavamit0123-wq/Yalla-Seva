package com.yallaseva.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.listing.provider_details.res.ProviderDetailRes
import com.yallaseva.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProviderDetailViewModel: ViewModel() {


    val providerDetailLiveData: MutableLiveData<ProviderDetailRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun providerDetailData(token:String,providerId:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getProviderDetailApi(""+token,providerId)

        call.enqueue(object : Callback<ProviderDetailRes> {
            override fun onResponse(call: Call<ProviderDetailRes>, response: Response<ProviderDetailRes>) {
                if (response.isSuccessful) {
                    providerDetailLiveData.value = response.body()
                }

                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        errorLiveData.value = errorResponse.message
                    } catch (e: Exception) {
                        errorLiveData.value = response.message()
                    }
                }
            }

            override fun onFailure(call: Call<ProviderDetailRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ProviderDetailRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}