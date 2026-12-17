package com.yallaseva.ui.activities

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.yallaseva.R
import com.yallaseva.databinding.ActivityPaymentMethodsBinding
import com.yallaseva.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallaseva.utils.MyConstants.RAZORPAY_KEY_ID
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.BookingApiHelper
import com.yallaseva.view_models.api_helpers.WalletApiHelper
import org.json.JSONException
import org.json.JSONObject

class PaymentMethodsActivity : BaseActivity() , PaymentResultWithDataListener {
    lateinit var binding: ActivityPaymentMethodsBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper

    var bookingIdIs=""
    var bookingId=""
    var name=""
    var phoneNumber=""
    var email=""
    var price=0

    var token=""
    var walletBalance = 0.0
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityPaymentMethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
//        changeBookingStatusViewModel=ViewModelProvider(this).get(ChangeBookingStatusViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

        bookingId=intent.getStringExtra("KeyBookingIdPay").toString()

        Log.d("MyTAG7847834", "bookingId1: $bookingId")
        name=intent.getStringExtra("KeyProviderName").toString()
        phoneNumber=intent.getStringExtra("KeyProviderPhone").toString()
        email=intent.getStringExtra("KeyProviderEmail").toString()
        price=intent.getIntExtra("KeyTotalPrice",0)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@PaymentMethodsActivity ,this, ContextCompat.getDrawable(
                this@PaymentMethodsActivity , R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }


        binding.btnPaidInCash
        loadWalletBalance()

        binding.btnPay.setOnClickListener {
            if(binding.btnPay.text=="Pay"){

                if (name.isEmpty())
                {
                    Toast.makeText(this, "Name is required!", Toast.LENGTH_SHORT).show()
                }
                else if (phoneNumber.isEmpty())
                {
                    Toast.makeText(this, "Phone number is required!", Toast.LENGTH_SHORT).show()
                }

                else if (email.isEmpty())
                {
                    Toast.makeText(this, "Email is required!", Toast.LENGTH_SHORT).show()
                }
                else if (price<0)
                {
                    Toast.makeText(this, "Please enter valid amount to be paid!", Toast.LENGTH_SHORT).show()
                }

                else if (binding.cbUseWallet.isChecked && walletBalance > 0) {
                    payUsingWallet()
                }
                else {
                    startRazorpayFor(price)
                }
            }

        }

    }


    private fun loadWalletBalance() {
        WalletApiHelper.getWallet(this, token) { res ->
            walletBalance = res?.data?.balance ?: 0.0
            binding.tvWalletBalance.text = "Balance ₹${walletBalance.toInt()}"
            binding.cbUseWallet.isEnabled = walletBalance > 0
        }
    }

    private fun payUsingWallet() {
        WalletApiHelper.payBooking(this, token, bookingId) { res ->
            val data = res?.data
            if (data == null) return@payBooking
            walletBalance = data.balance ?: walletBalance
            binding.tvWalletBalance.text = "Balance ₹${walletBalance.toInt()}"
            if (data.fullyPaid == true) {
                Toast.makeText(this, "Paid with wallet", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                val remaining = data.remaining ?: 0.0
                if (remaining > 0) startRazorpayFor(remaining.toInt())
            }
        }
    }

    private fun startRazorpayFor(amountRupees: Int) {
        val amount = Math.round(amountRupees.toFloat() * 100)
        val createOrderReq = CreateOrderReq(amount, "INR", "" + bookingId)
        BookingApiHelper.createOrderApiCall(this, createOrderReq) { createOrderRes ->
            if (createOrderRes != null) {
                startPayment("" + createOrderRes.amount, "" + createOrderRes.id, "" + bookingId,
                    "" + name, "" + phoneNumber, "" + email)
            } else {
                Toast.makeText(this, "Try Again!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startPayment(amount:String,orderId:String,bookingId:String,name:String,phoneNumber:String,email:String) {
        Log.d("MyTAG7847834", "bookingId3: $bookingId")
        Log.d("TAG878781212", "orderId: $orderId")

        bookingIdIs=bookingId
        // initialize Razorpay account.
        val checkout = Checkout()

        // set your id as below
        checkout.setKeyID(RAZORPAY_KEY_ID)

        // set image
        checkout.setImage(R.drawable.img_gray_male)

        // initialize json object
        val objectJson = JSONObject()
        try {
            // to put name
            objectJson.put("name", ""+name)

            val note=if(bookingId.isEmpty()) "NA" else "Booking Id: "+bookingId
            // put description
            objectJson.put("description", ""+note)

            // to set theme color
            objectJson.put("theme.color", "")

            // put the currency
            objectJson.put("currency", "INR")

            // Pass the order_id from backend
            Log.d("TAG878781212", "orderId1: $orderId")
            objectJson.put("order_id", orderId) // Include the generated order ID ord_326565

            // put amount
            objectJson.put("amount", amount)

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 1)

            objectJson.put("retry", retryObj)

            val prefillObj = JSONObject()
            prefillObj.put("email", ""+email)
            prefillObj.put("contact", ""+phoneNumber)

            objectJson.put("prefill", prefillObj)



            // open razorpay to checkout activity
            Log.d("TAG878781212", "objectJson: $objectJson")
            checkout.open(this@PaymentMethodsActivity, objectJson)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }


    override fun onPaymentSuccess(p0: String?, p1: PaymentData?) {

        val paymentId = p1?.paymentId
        val orderId = p1?.orderId
        val paymentSignature = p1?.signature

        // Log and Toast the details for debugging
        Toast.makeText(this, "Payment successful.", Toast.LENGTH_SHORT).show()
        Log.d("TAG878781212", "Payment successful: Payment ID = $paymentId, Order ID = $orderId, Signature = $paymentSignature, amt= $price")


        binding.tvPaymentStatus.apply {

            text="Paid"
            setTextColor(ContextCompat.getColor(this@PaymentMethodsActivity,R.color.dark_green))
            background=ContextCompat.getDrawable(this@PaymentMethodsActivity,R.color.opacity_green)
            binding.btnPay.text = "Add Review"
            binding.btnPay.setOnClickListener {
                Toast.makeText(this@PaymentMethodsActivity, "Already Paid.", Toast.LENGTH_SHORT).show()
            }

        }

        changeBookingStatusApiCall(bookingIdIs,orderId)
    }

    override fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {

        Toast.makeText(this, "Payment Failed!", Toast.LENGTH_SHORT).show()
        Log.d("TAG1212", "Payment Failed due to error ")

    }





    private fun changeBookingStatusApiCall(bookingIdIs: String, orderId: String?) {

        val changeBookingStatusReq= ChangeBookingStatusReq(""+bookingIdIs,"UPI","Paid",""+price,""+orderId)

        BookingApiHelper.changeBookingStatusApiCall(this
            ,""+token,changeBookingStatusReq){changeBookingStatusRes->

            Log.d("MyTAG", "changeBookingStatusApiCall: ${changeBookingStatusRes?.message}")

            val changeBookingStatusData=changeBookingStatusRes?.data
            binding.btnPay.text="Paid"

            binding.tvRedirected.visibility=View.VISIBLE
            Handler().postDelayed({

                finish()

            },5000)
        }
    }


}