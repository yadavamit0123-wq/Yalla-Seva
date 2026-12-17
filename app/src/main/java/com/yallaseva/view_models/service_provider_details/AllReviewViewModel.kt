package com.yallaseva.view_models.service_provider_details

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.listing.all_reviews.res.AllReviewRes
import com.yallaseva.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AllReviewViewModel: ViewModel() {


    val allReviewLiveData: MutableLiveData<AllReviewRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun allReviewData(token:String,page:String,limit:String,providerId:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllReviewApi(""+token,page,limit,providerId)

        call.enqueue(object : Callback<AllReviewRes> {
            override fun onResponse(call: Call<AllReviewRes>, response: Response<AllReviewRes>) {
                if (response.isSuccessful) {
                    allReviewLiveData.value = response.body()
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

            override fun onFailure(call: Call<AllReviewRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AllReviewRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}