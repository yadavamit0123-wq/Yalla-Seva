package com.yallaseva.view_models

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.yallaseva.models_api.auth.social_login.google.req.GoogleLoginReq
import com.yallaseva.models_api.auth.social_login.google.res.GoogleLoginRes
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.utils.RetrofitBuilder
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginGoogleViewModel: ViewModel() {

    val loginGoogleLiveData: MutableLiveData<GoogleLoginRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun loginGoogleData(loginGoogleReq: GoogleLoginReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postGoogleLoginApi(loginGoogleReq)

        call.enqueue(object : Callback<GoogleLoginRes> {
            override fun onResponse(call: Call<GoogleLoginRes>, response: Response<GoogleLoginRes>) {
                if (response.isSuccessful) {
                    loginGoogleLiveData.value = response.body()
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

            override fun onFailure(call: Call<GoogleLoginRes>, t: Throwable) {
                Log.d("TAG222", "onFailure GoogleLoginRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}