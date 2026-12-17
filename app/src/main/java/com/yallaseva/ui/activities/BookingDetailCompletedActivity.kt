package com.yallaseva.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.ActivityBookingDetailCompletedBinding
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.ui.activities.agora.VoiceCallActivity
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.BookingApiHelper

class BookingDetailCompletedActivity : BaseActivity() {
    lateinit var binding: ActivityBookingDetailCompletedBinding
//    lateinit var bookingDetailViewModel: BookingDetailViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var CHANNEL_ID = ""
    var userId=""
    var lat=""
    var long=""
    var token=""

    var bookingId=""
//    var isFirstTime=true
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityBookingDetailCompletedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","")
        long=sharedPreferencesHelper.getString("KeyCurrentLong","")

        userId=sharedPreferencesHelper.getString("KeyUserId","")


//        bookingDetailViewModel= ViewModelProvider(this).get(BookingDetailViewModel::class.java)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookingDetailCompletedActivity ,this, ContextCompat.getDrawable(
                this@BookingDetailCompletedActivity , R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }




        bookingId=intent.getStringExtra("KeyBookingId").toString()
//        if(bookingId != null) {
//            Log.d("TAG8778243", "isFirstTime1: $isFirstTime")
//            isFirstTime=false
//            bookingDetailApiCall(bookingId)
//        }


    }

    override fun onResume() {
        super.onResume()

        Log.d("TAG8778243", "onResume: ")
        if(bookingId != null) {
            Log.d("TAG8778243", "onResume: ")

            binding.btnPaidInCash.visibility=View.GONE

            binding.btnPay.text = "Add Review"
            bookingDetailApiCall(bookingId)
        }
        else{
            Log.d("TAG878781212", "onResume: booking id is null")
        }

    }

    private fun bookingDetailApiCall(bookingId: String) {
        binding.lpbLoader.visibility= View.VISIBLE
        binding.shimmerLoader.visibility= View.VISIBLE

        BookingApiHelper.bookingDetailsApiCall(this,""+token,""+bookingId){ bookingDetailRes->
            if(bookingDetailRes != null) {

                bookingDetailRes?.data?.apply {

                    binding.tvCategory.text = category_name

                    Glide.with(this@BookingDetailCompletedActivity)
                        .load(category_image)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray)
                        .into(binding.ivCategory)

                    binding.tvBookingShowIdValue.text=bookingDetailRes.data.bookingId
                    binding.tvDateValue.text = date
                    binding.tvTotalPriceValue.text = "$price"


                    binding.tvPlaceValue.text = "Noida"
                    binding.tvTimeValue.text = "$hour $time"
                    binding.tvStatusValue.text = when (booking_status) {
                        0 -> "Initiated"
                        1 -> "Accepted"
                        2 -> "Completed"
                        3 -> "Canceled"
                        else -> ""
                    }
                    val paymentStatus=intent.getStringExtra("KeyPaymentStatus")

                    binding.tvPaymentStatus.apply {
                        if(paymentStatus=="Paid"){
                            text="Paid"
                            setTextColor(ContextCompat.getColor(this@BookingDetailCompletedActivity,R.color.dark_green))
                            background=ContextCompat.getDrawable(this@BookingDetailCompletedActivity,R.color.opacity_green)
                            //        binding.ivLogoAndName.setOnClickListener {
//            startActivity(Intent(this@HomeActivity, MainActivity::class.java))
////
//        }
                            binding.btnPaidInCash.visibility=View.GONE

                            binding.btnPay.text = "Add Review"
                            binding.btnPay.setOnClickListener {
//                            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Starting...",0)
//                            binding.btnPay.text = ""


                                val intent= Intent(this@BookingDetailCompletedActivity, AddReviewActivity::class.java)
                                intent.putExtra("KeyProviderId",service_provider._id)
                                intent.putExtra("KeyProviderDetails",service_provider)
                                intent.putExtra("KeyCategoryId",categoryId)
                                startActivity(intent)

                            }
                        }
                        else{
                            text="Payment Pending"
                            setTextColor(ContextCompat.getColor(this@BookingDetailCompletedActivity,R.color.star_yellow))
                            background=ContextCompat.getDrawable(this@BookingDetailCompletedActivity,R.color.opacity_yellow)

//                        binding.btnPay.visibility=View.VISIBLE
                            binding.btnPaidInCash.visibility=View.VISIBLE

                            binding.btnPay.text = "Pay"
                            binding.apply {
                                btnPay.setOnClickListener {
                                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Starting...",0)
                                    binding.btnPay.text = ""
                                    bookingDetailRes.data.apply {
                                        goToPaymentPage(""+_id,
                                            ""+tvPersonName.text.toString().trim(),
                                            ""+tvPersonPhone.text.toString().trim(),
                                            ""+tvPersonEmail.text.toString().trim(),
                                            price)
                                    }

                                }

                                binding.btnPaidInCash.setOnClickListener {
                                    val intent= Intent(this@BookingDetailCompletedActivity,CashPayPinActivity::class.java)
                                    intent.putExtra("KeyBookingIdPay",""+_id)
                                    intent.putExtra("KeyProviderName",""+tvPersonName.text.toString().trim())
                                    intent.putExtra("KeyProviderPhone",""+tvPersonPhone.text.toString().trim())
                                    intent.putExtra("KeyProviderEmail",""+tvPersonEmail.text.toString().trim())
                                    intent.putExtra("KeyTotalPrice",price)
                                    startActivity(intent)
                                }
                            }
                        }
                    }

                    service_provider.apply {
                        Glide.with(this@BookingDetailCompletedActivity)
                            .load(userImg)
                            .placeholder(R.drawable.loading_gif)
                            .error(R.drawable.img_gray_male)
                            .into(binding.ivProviderPic)

                        binding.tvPersonName.text = first_name + " " + last_name
                        binding.tvPersonPhone.text = mobile
                        binding.tvPersonEmail.text = email
                        binding.tvPersonAddress.text = "$area, $district"

                        val toUserId=_id

                        val arrPersonDetail=ArrayList<String>()
                        arrPersonDetail.add(userImg)
                        arrPersonDetail.add(first_name+" "+last_name)
                        arrPersonDetail.add("male")
                        arrPersonDetail.add("Bio")
                        arrPersonDetail.add(toUserId)
                        arrPersonDetail.add(userId)

                        CHANNEL_ID=userId+toUserId

                        binding.apply {
                            ivCallBtn.setOnClickListener {
                                Intent(this@BookingDetailCompletedActivity, VoiceCallActivity::class.java).apply {
                                    putExtra("KeyPersonDetail", arrPersonDetail)
                                    putExtra("KeyIsComingCall", false)
                                    putExtra("KeyChannelId", CHANNEL_ID)
                                    startActivity(this)
                                }

                            }

                            ivChatBtn.setOnClickListener {
                                val intent= Intent(this@BookingDetailCompletedActivity, ChatActivity::class.java)
                                intent.putExtra("KeyPersonDetail",arrPersonDetail)
                                startActivity(intent)
                            }

                            ivViewMapBtn.setOnClickListener {
                                val lat = lat // Assuming data is a valid object with latitude
                                val lng = long // Corrected to use longitude

                                if (lat != null && lng != null) {
                                    val geoUri = "geo:0,0?q=$lat,$lng($first_name $last_name)"
                                    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                                    mapIntent.setPackage("com.google.android.apps.maps") // Specify package to ensure Google Maps is used

                                    Log.d("My_TAG346", "geoUri: $geoUri")
                                    startActivity(mapIntent)

                                } else {
                                    Toast.makeText(this@BookingDetailCompletedActivity, "Invalid location data.", Toast.LENGTH_SHORT).show()
                                    Log.d("My_TAG346", "Invalid latitude or longitude.")
                                }
                            }

                        }
                    }
                }
                binding.lpbLoader.visibility= View.INVISIBLE
                binding.shimmerLoader.visibility= View.GONE
            }
            else{
                binding.lpbLoader.visibility= View.INVISIBLE
                binding.shimmerLoader.visibility= View.GONE
                finish()
            }

        }
    }

    private fun goToPaymentPage(bookingId: String,name: String, phoneNumber: String, email: String, price: Int) {

        Handler().postDelayed({
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnPay.text="Pay"

            Toast.makeText(this, "Payment started.", Toast.LENGTH_SHORT).show()
            val intent=Intent(this@BookingDetailCompletedActivity,PaymentMethodsActivity::class.java)
            intent.apply {
                putExtra("KeyBookingIdPay",bookingId)
                putExtra("KeyProviderName",name)
                putExtra("KeyProviderPhone",phoneNumber)
                putExtra("KeyProviderEmail",email)
                putExtra("KeyTotalPrice",price)
            }
            startActivity(intent)

        },1000)

    }
    

    
}