package com.yallaseva.view_models.booking

class BookingDetailViewModel/*: ViewModel() {


    val bookingDetailLiveData: MutableLiveData<BookingDetailRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun bookingDetailData(token:String,bookingId:String) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getBookingDetailApi(""+token,bookingId)

        call.enqueue(object : Callback<BookingDetailRes> {
            override fun onResponse(call: Call<BookingDetailRes>, response: Response<BookingDetailRes>) {
                if (response.isSuccessful) {
                    bookingDetailLiveData.value = response.body()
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

            override fun onFailure(call: Call<BookingDetailRes>, t: Throwable) {
                Log.d("TAG222", "onFailure BookingDetailRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/