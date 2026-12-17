package com.yallaseva.view_models.api_helpers

import android.content.Context
import android.widget.Toast
import com.google.gson.Gson
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.wallet.PayBookingReq
import com.yallaseva.models_api.wallet.PayBookingRes
import com.yallaseva.models_api.wallet.RechargeConfirmReq
import com.yallaseva.models_api.wallet.RechargeOrderReq
import com.yallaseva.models_api.wallet.RechargeOrderRes
import com.yallaseva.models_api.wallet.WalletRes
import com.yallaseva.utils.RetrofitBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object WalletApiHelper {
    fun getWallet(context: Context, token: String, callback: (WalletRes?) -> Unit) {
        RetrofitBuilder.apiService.getWalletApi(token).enqueue(object : Callback<WalletRes> {
            override fun onResponse(call: Call<WalletRes>, response: Response<WalletRes>) {
                if (response.isSuccessful) callback(response.body())
                else {
                    showError(context, response)
                    callback(null)
                }
            }
            override fun onFailure(call: Call<WalletRes>, t: Throwable) {
                Toast.makeText(context, "Could not load wallet", Toast.LENGTH_SHORT).show()
                callback(null)
            }
        })
    }

    fun rechargeOrder(context: Context, token: String, amount: Int, callback: (RechargeOrderRes?) -> Unit) {
        RetrofitBuilder.apiService.postWalletRechargeOrderApi(token, RechargeOrderReq(amount))
            .enqueue(object : Callback<RechargeOrderRes> {
                override fun onResponse(call: Call<RechargeOrderRes>, response: Response<RechargeOrderRes>) {
                    if (response.isSuccessful) callback(response.body())
                    else {
                        showError(context, response)
                        callback(null)
                    }
                }
                override fun onFailure(call: Call<RechargeOrderRes>, t: Throwable) {
                    Toast.makeText(context, "Could not start recharge", Toast.LENGTH_SHORT).show()
                    callback(null)
                }
            })
    }

    fun confirmRecharge(context: Context, token: String, body: RechargeConfirmReq, callback: (WalletRes?) -> Unit) {
        RetrofitBuilder.apiService.postWalletRechargeConfirmApi(token, body)
            .enqueue(object : Callback<WalletRes> {
                override fun onResponse(call: Call<WalletRes>, response: Response<WalletRes>) {
                    if (response.isSuccessful) callback(response.body())
                    else {
                        showError(context, response)
                        callback(null)
                    }
                }
                override fun onFailure(call: Call<WalletRes>, t: Throwable) {
                    callback(null)
                }
            })
    }

    fun payBooking(context: Context, token: String, bookingId: String, callback: (PayBookingRes?) -> Unit) {
        RetrofitBuilder.apiService.postPayBookingWithWalletApi(token, PayBookingReq(bookingId))
            .enqueue(object : Callback<PayBookingRes> {
                override fun onResponse(call: Call<PayBookingRes>, response: Response<PayBookingRes>) {
                    if (response.isSuccessful) callback(response.body())
                    else {
                        showError(context, response)
                        callback(null)
                    }
                }
                override fun onFailure(call: Call<PayBookingRes>, t: Throwable) {
                    Toast.makeText(context, "Wallet payment failed", Toast.LENGTH_SHORT).show()
                    callback(null)
                }
            })
    }

    private fun showError(context: Context, response: Response<*>) {
        val message = try {
            Gson().fromJson(response.errorBody()?.string(), ErrorRes::class.java)?.message
        } catch (e: Exception) {
            null
        }
        Toast.makeText(context, message ?: "Request failed", Toast.LENGTH_SHORT).show()
    }
}
