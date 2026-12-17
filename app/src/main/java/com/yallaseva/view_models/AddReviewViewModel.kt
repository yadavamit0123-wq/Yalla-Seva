package com.yallaseva.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.review.add_review.req.AddReviewReq
import com.yallaseva.models_api.review.add_review.res.AddReviewRes
import com.yallaseva.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddReviewViewModel: ViewModel() {


    val addReviewLiveData: MutableLiveData<AddReviewRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun addReviewData(token:String,addReviewReq: AddReviewReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postAddReviewApi(""+token,addReviewReq)

        call.enqueue(object : Callback<AddReviewRes> {
            override fun onResponse(call: Call<AddReviewRes>, response: Response<AddReviewRes>) {
                if (response.isSuccessful) {
                    addReviewLiveData.value = response.body()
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

            override fun onFailure(call: Call<AddReviewRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AddReviewRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}