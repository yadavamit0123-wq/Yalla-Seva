package com.yallaseva.ui.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.yallaseva.R
import com.yallaseva.databinding.ActivityCashPayPinBinding
import com.yallaseva.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.BookingApiHelper

class CashPayPinActivity : BaseActivity() {
    lateinit var binding: ActivityCashPayPinBinding
    lateinit var otp:String

    lateinit var sharedPreferencesHelper:SharedPreferencesHelper


    var token=""
    var bookingId=""
    var name=""
    var phoneNumber=""
    var email=""
    var price=0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityCashPayPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        checkNotificationPermission()

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")

        bookingId=intent.getStringExtra("KeyBookingIdPay").toString()

        Log.d("MyTAG7847834", "bookingId1: $bookingId")
        name=intent.getStringExtra("KeyProviderName").toString()
        phoneNumber=intent.getStringExtra("KeyProviderPhone").toString()
        email=intent.getStringExtra("KeyProviderEmail").toString()
        price=intent.getIntExtra("KeyTotalPrice",0)

        Log.d("MyTAG984389", "bookingId: $bookingId $name $phoneNumber $email $price")

        // Iterate through all EditText fields
        val editTexts = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)
        // Add TextWatcher and OnKeyListener for each EditText
        for (i in editTexts.indices) {
            val currentEditText = editTexts[i]
            val nextEditText = if (i < editTexts.lastIndex) editTexts[i + 1] else null
            val previousEditText = if (i > 0) editTexts[i - 1] else null

            // Add TextWatcher
            currentEditText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(editable: Editable) {
                    if (editable.length == 1 && nextEditText != null) {
                        nextEditText.requestFocus()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            // Add OnKeyListener
            currentEditText.setOnKeyListener { v, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentEditText.text.isEmpty() && previousEditText != null) {
                    previousEditText.text = null
                    previousEditText.requestFocus()
                    true
                } else {
                    false
                }
            }
        }

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@CashPayPinActivity ,this, ContextCompat.getDrawable(
                this@CashPayPinActivity , R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.btnContinue.setOnClickListener {

            if (binding.etOtp1.text.toString()==""||binding.etOtp2.text.toString()==""||
                binding.etOtp3.text.toString() ==""||binding.etOtp4.text.toString()=="")
            {

                Toast.makeText(this, "Pin is required!", Toast.LENGTH_SHORT).show()
            }
            else{
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Verifying...",0)
                binding.btnContinue.text = ""
                otp=(binding.etOtp1.text.toString()+binding.etOtp2.text.toString()
                        +binding.etOtp3.text.toString()
                        +binding.etOtp4.text.toString())


                verifyPinApiCall(bookingId)
            }
        }

    }

    private fun verifyPinApiCall(bookingId: String) {
        BookingApiHelper.verifyPinApiCall(""+token,""+bookingId,""+otp){ verifyPinRes->
            if(verifyPinRes != null) {
                Toast.makeText(this, "Pin verification successful.", Toast.LENGTH_SHORT).show()

                Log.d("MyTAG", "" + verifyPinRes?.message)
                showLoaderWithTextOnButton(binding.clLoaderText, binding.tvLoader, "", 1)
                binding.btnContinue.text = "Continue"

                changeBookingStatusApiCall(bookingId)
            }
            else{
                Toast.makeText(this, "Pin verification failed.", Toast.LENGTH_SHORT).show()
                showLoaderWithTextOnButton(binding.clLoaderText, binding.tvLoader, "", 1)
                binding.btnContinue.text = "Continue"
            }
        }

    }

    private fun changeBookingStatusApiCall(bookingId: String) {

        val changeBookingStatusReq= ChangeBookingStatusReq(""+bookingId,"CASH","Paid",""+price,""+bookingId)

        BookingApiHelper.changeBookingStatusApiCall(this
            ,""+token,changeBookingStatusReq){changeBookingStatusRes->

            Log.d("MyTAG", "changeBookingStatusApiCall: ${changeBookingStatusRes?.message}")

            val changeBookingStatusData=changeBookingStatusRes?.data

            Toast.makeText(this, "Payment Verified.", Toast.LENGTH_SHORT).show()
            Log.d("MyTAG", "Payment Verified}")
            finish()
        }
    }
}