package com.yallaseva.view_models.api_helpers

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.yallaseva.models_api.bookings.booking_detail.res.BookingDetailRes
import com.yallaseva.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallaseva.models_api.bookings.change_status.res.ChangeBookingStatusRes
import com.yallaseva.models_api.bookings.create_booking.req.CreateBookingReq
import com.yallaseva.models_api.bookings.create_booking.res.CreateBookingRes
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallaseva.models_api.bookings.create_order.res.CreateOrderRes
import com.yallaseva.models_api.bookings.verify_pin.res.VerifyPinRes
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object BookingApiHelper {
    
    fun createBookingApiCall(
        context: Context,
        token: String,
        createBookingReq: CreateBookingReq,
        callback: (createBookingRes: CreateBookingRes?) -> Unit
    ) {

        
        var receivedData: CreateBookingRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postCreateBookingApi(""+token,createBookingReq)

        call.enqueue(object : Callback<CreateBookingRes> {
            override fun onResponse(
                call: Call<CreateBookingRes>,
                response: Response<CreateBookingRes>
            ) {
                if (response.isSuccessful) {

                    val createBookingRes = response.body()


                    receivedData= createBookingRes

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

            override fun onFailure(call: Call<CreateBookingRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }

    fun bookingDetailsApiCall(
        context: Context,
        token: String,
        bookingId:String,
        callback: (bookingDetailRes: BookingDetailRes?) -> Unit
    ) {


        var receivedData: BookingDetailRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getBookingDetailApi(""+token,bookingId)

        call.enqueue(object : Callback<BookingDetailRes> {
            override fun onResponse(
                call: Call<BookingDetailRes>,
                response: Response<BookingDetailRes>
            ) {
                if (response.isSuccessful) {

                    val bookingDetailRes = response.body()


                    receivedData= bookingDetailRes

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

            override fun onFailure(call: Call<BookingDetailRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }


    fun changeBookingStatusApiCall(
        context: Context,
        token: String,
        changeBookingStatusReq: ChangeBookingStatusReq,
        callback: (changeBookingStatusRes: ChangeBookingStatusRes?) -> Unit
    ) {


        var receivedData: ChangeBookingStatusRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.postChangeBookingStatusApi(""+token,changeBookingStatusReq)

        call.enqueue(object : Callback<ChangeBookingStatusRes> {
            override fun onResponse(
                call: Call<ChangeBookingStatusRes>,
                response: Response<ChangeBookingStatusRes>
            ) {
                if (response.isSuccessful) {

                    val changeBookingStatusRes = response.body()


                    receivedData= changeBookingStatusRes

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

            override fun onFailure(call: Call<ChangeBookingStatusRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }



    fun createOrderApiCall(
        context: Context,
        createOrderReq: CreateOrderReq,
        callback: (createOrderRes: CreateOrderRes?) -> Unit
    ) {
        val apiService = RetrofitBuilder.razorpayApiService
        val call = apiService.createOrderApi(createOrderReq)

        var receivedData: CreateOrderRes? = null

        call.enqueue(object : Callback<CreateOrderRes> {
            override fun onResponse(
                call: Call<CreateOrderRes>,
                response: Response<CreateOrderRes>
            ) {
                if(response.isSuccessful) {
                    val createOrderRes = response.body()
                    receivedData = createOrderRes
                    receivedData?.let { callback(it) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("OrderError", "ApiCall: $errorMessage")
                        Toast.makeText(context, "$errorMessage", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("OrderError", "ApiCall: $errorMessage")
                        Toast.makeText(context, "$errorMessage", Toast.LENGTH_SHORT).show()
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<CreateOrderRes>, t: Throwable) {
                Toast.makeText(context, "Try Again! " + t.message, Toast.LENGTH_SHORT).show()
                Log.d("OrderFailure", "Try Again! " + t.message)
                callback(receivedData)
            }
        })

    }



        fun verifyPinApiCall(
        token: String,
        bookingId:String,
        pin:String,

        callback: (verifyPinRes: VerifyPinRes?) -> Unit
    ) {


        var receivedData: VerifyPinRes? = null

        val apiService = RetrofitBuilder.apiService
        val call = apiService.getVerifyPinApi(""+token,""+bookingId,""+pin, status = "2")

        call.enqueue(object : Callback<VerifyPinRes> {
            override fun onResponse(
                call: Call<VerifyPinRes>,
                response: Response<VerifyPinRes>
            ) {
                if (response.isSuccessful) {

                    val verifyPinRes = response.body()


                    receivedData= verifyPinRes

                    receivedData?.let { callback(it) }

                } else {

                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG12345", "ApiCall: $errorMessage")
                    }
                    callback(receivedData)
                }
            }

            override fun onFailure(call: Call<VerifyPinRes>, t: Throwable) {
                Log.d("MyTAG12345", "Try Again! " + t.message)
                callback(receivedData)
            }
        })
    }
}