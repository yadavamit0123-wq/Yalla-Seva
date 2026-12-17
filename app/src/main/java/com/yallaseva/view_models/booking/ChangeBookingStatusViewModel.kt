package com.yallaseva.view_models.booking

class ChangeBookingStatusViewModel/*: ViewModel() {


    val changeBookingStatusLiveData: MutableLiveData<ChangeBookingStatusRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun changeBookingStatusData(token:String,changeBookingStatusReq: ChangeBookingStatusReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postChangeBookingStatusApi(""+token,changeBookingStatusReq)

        call.enqueue(object : Callback<ChangeBookingStatusRes> {
            override fun onResponse(call: Call<ChangeBookingStatusRes>, response: Response<ChangeBookingStatusRes>) {
                if (response.isSuccessful) {
                    changeBookingStatusLiveData.value = response.body()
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

            override fun onFailure(call: Call<ChangeBookingStatusRes>, t: Throwable) {
                Log.d("TAG222", "onFailure ChangeBookingStatusRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/