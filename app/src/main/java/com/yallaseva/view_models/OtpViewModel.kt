package com.yallaseva.view_models

class OtpViewModel/*: ViewModel() {


    val otpLiveData: MutableLiveData<OtpRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun otpData(token:String,countryCode:String, otp:String,mobile:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getVerifyOtpApi(""+token
            ,countryCode,otp,mobile, userType)

        call.enqueue(object : Callback<OtpRes> {
            override fun onResponse(call: Call<OtpRes>, response: Response<OtpRes>) {
                if (response.isSuccessful) {
                    otpLiveData.value = response.body()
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

            override fun onFailure(call: Call<OtpRes>, t: Throwable) {
                Log.d("TAG222", "onFailure OtpRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/