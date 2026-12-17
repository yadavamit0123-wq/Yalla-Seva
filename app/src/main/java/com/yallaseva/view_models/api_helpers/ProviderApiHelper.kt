package com.yallaseva.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.listing.all_providers.res.AllProviderRes
import com.yallaseva.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object ProviderApiHelper {
    
    fun allProvidersApiCall(
        context: Context,
        token: String,
        currentPage: String,
        limit: String,
        categoryId: String,
        search: String,
        callback: (allProviderRes: AllProviderRes?) -> Unit
    ) {

        
        var receivedData: AllProviderRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllProviderApi(""+token,
            ""+currentPage,""+limit,""+categoryId
            ,""+search)

        call.enqueue(object : Callback<AllProviderRes> {
            override fun onResponse(
                call: Call<AllProviderRes>,
                response: Response<AllProviderRes>
            ) {
                if (response.isSuccessful) {

                    val allProviderRes = response.body()


                    receivedData= allProviderRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                        Toast.makeText(context, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<AllProviderRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }
}