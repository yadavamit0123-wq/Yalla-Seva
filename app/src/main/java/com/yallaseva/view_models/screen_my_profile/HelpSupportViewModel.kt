package com.yallaseva.view_models.screen_my_profile

class HelpSupportViewModel/*: ViewModel() {


    val helpSupportLiveData: MutableLiveData<HelpSupportRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun helpSupportData(token:String,helpSupportReq: HelpSupportReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postHelpSupportApi(""+token,helpSupportReq)

        call.enqueue(object : Callback<HelpSupportRes> {
            override fun onResponse(call: Call<HelpSupportRes>, response: Response<HelpSupportRes>) {
                if (response.isSuccessful) {
                    helpSupportLiveData.value = response.body()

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

            override fun onFailure(call: Call<HelpSupportRes>, t: Throwable) {
                Log.d("TAG222", "onFailure HelpSupportRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/