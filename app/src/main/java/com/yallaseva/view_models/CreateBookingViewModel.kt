package com.yallaseva.view_models

class CreateBookingViewModel /*:ViewModel(){

    val createBookingLiveData: MutableLiveData<CreateBookingRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()

    fun createBookingData(token:String,createBookingReq: CreateBookingReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postCreateBookingApi(""+token,createBookingReq)

        call.enqueue(object : Callback<CreateBookingRes> {
            override fun onResponse(call: retrofit2.Call<CreateBookingRes>, response: Response<CreateBookingRes>) {
                if (response.isSuccessful) {
                    createBookingLiveData.value = response.body()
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

            override fun onFailure(call: retrofit2.Call<CreateBookingRes>, t: Throwable) {
                Log.d("TAG222", "onFailure CreateBookingRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }

}*/