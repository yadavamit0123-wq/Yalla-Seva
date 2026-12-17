package com.yallaseva.view_models

class ProfileViewModel/*: ViewModel() {


    val profileLiveData: MutableLiveData<ProfileRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()
    private var isRunning = false

    fun profileData(token:String) {

        if (isRunning) {
            return  // Don't send notification if already in progress
        }

        isRunning=true

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getProfileApi(""+token)

        call.enqueue(object : Callback<ProfileRes> {
            override fun onResponse(call: Call<ProfileRes>, response: Response<ProfileRes>) {
                isRunning = false
                if (response.isSuccessful) {
                    profileLiveData.value = response.body()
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

            override fun onFailure(call: Call<ProfileRes>, t: Throwable) {
                isRunning = false
                Log.d("TAG222", "onFailure ProfileRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/