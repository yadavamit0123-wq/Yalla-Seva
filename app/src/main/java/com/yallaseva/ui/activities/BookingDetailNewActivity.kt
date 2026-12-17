package com.yallaseva.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.ActivityBookingDetailNewBinding
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.ui.activities.agora.VoiceCallActivity
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.BookingApiHelper

class BookingDetailNewActivity : BaseActivity() {
    lateinit var binding: ActivityBookingDetailNewBinding
//    lateinit var bookingDetailViewModel: BookingDetailViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    var CHANNEL_ID = ""
    var userId=""
    var lat=""
    var long=""
    var token=""
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityBookingDetailNewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","")
        long=sharedPreferencesHelper.getString("KeyCurrentLong","")

        userId=sharedPreferencesHelper.getString("KeyUserId","")

//        bookingDetailViewModel= ViewModelProvider(this).get(BookingDetailViewModel::class.java)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookingDetailNewActivity,this, ContextCompat.getDrawable(
                this@BookingDetailNewActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }



        val bookingId=intent.getStringExtra("KeyBookingId")
        if(bookingId != null) {
            bookingDetailApiCall(bookingId)
        }
    }



    private fun bookingDetailApiCall(bookingId: String) {
        binding.lpbLoader.visibility= View.VISIBLE
        binding.shimmerLoader.visibility= View.VISIBLE

        BookingApiHelper.bookingDetailsApiCall(this,""+token,""+bookingId){ bookingDetailRes->
            if(bookingDetailRes != null) {
                Log.d("TAG19292", "bookingDetailApiCall1: $bookingDetailRes")
                bookingDetailRes?.data?.apply {
                    Log.d("TAG19292", "bookingDetailApiCall2: $bookingDetailRes")

                    binding.tvCategory.text = category_name

                    Glide.with(this@BookingDetailNewActivity)
                        .load(category_image)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray)
                        .into(binding.ivCategory)


                    binding.tvBookingShowIdValue.text = bookingDetailRes.data.bookingId
                    binding.tvDateValue.text = date
                    binding.tvTotalPriceValue.text = "$price"

                    val arrPin = pin.toString()
                    Log.d("TAG19292", "bookingDetailApiCall: $arrPin")
                    binding.tvPin0.text= arrPin[0].toString()
                    binding.tvPin1.text= arrPin[1].toString()
                    binding.tvPin2.text= arrPin[2].toString()
                    binding.tvPin3.text= arrPin[3].toString()

                    binding.tvPlaceValue.text = "Noida"
                    binding.tvTimeValue.text = "$hour $time"
                    binding.tvStatusValue.text = when (booking_status) {
                        0 -> "Initiated"
                        1 -> "Accepted"
                        2 -> "Completed"
                        3 -> "Canceled"
                        else -> ""
                    }

                    service_provider.apply {
                        Glide.with(this@BookingDetailNewActivity)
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
                                Intent(this@BookingDetailNewActivity, VoiceCallActivity::class.java).apply {
                                    putExtra("KeyPersonDetail", arrPersonDetail)
                                    putExtra("KeyIsComingCall", false)
                                    putExtra("KeyChannelId", CHANNEL_ID)
                                    startActivity(this)
                                }

                            }

                            ivChatBtn.setOnClickListener {
                                val intent= Intent(this@BookingDetailNewActivity, ChatActivity::class.java)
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
                                    Toast.makeText(this@BookingDetailNewActivity, "Invalid location data.", Toast.LENGTH_SHORT).show()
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

    

    
}