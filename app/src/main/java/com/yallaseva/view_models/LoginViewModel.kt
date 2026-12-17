package com.yallaseva.view_models

class LoginViewModel /*: ViewModel() {

    val loginLiveData: MutableLiveData<LoginRes?> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()


    fun loginData(loginReq: LoginReq) {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.postLoginApi(loginReq)

        call.enqueue(object : Callback<LoginRes> {
            override fun onResponse(call: Call<LoginRes>, response: Response<LoginRes>) {
                if (response.isSuccessful) {
                    loginLiveData.value = response.body()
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

            override fun onFailure(call: Call<LoginRes>, t: Throwable) {
                Log.d("TAG222", "onFailure LoginRes: $t")
                errorLiveData.value = "Try Again! $t"
            }
        })
    }
}*/