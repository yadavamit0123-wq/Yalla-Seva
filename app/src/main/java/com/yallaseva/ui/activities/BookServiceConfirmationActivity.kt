package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.ActivityBookServiceConfirmationBinding
import com.yallaseva.models_api.bookings.create_booking.req.CreateBookingReq
import com.yallaseva.ui.activities.OtpActivity.Companion.myToken
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.ui.activities.agora.VoiceCallActivity
import com.yallaseva.utils.LocationHelper
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.BookingApiHelper

class BookServiceConfirmationActivity : BaseActivity() {
    lateinit var binding: ActivityBookServiceConfirmationBinding
//    lateinit var createBookingViewModel: CreateBookingViewModel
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
        binding= ActivityBookServiceConfirmationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","")
        long=sharedPreferencesHelper.getString("KeyCurrentLong","")

        userId=sharedPreferencesHelper.getString("KeyUserId","")

//        bookingDetailViewModel=ViewModelProvider(this).get(BookingDetailViewModel::class.java)
//        createBookingViewModel=ViewModelProvider(this).get(CreateBookingViewModel::class.java)

        //val bookingId=intent.getStringExtra("KeyBookingId").toString()

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookServiceConfirmationActivity,this, ContextCompat.getDrawable(
                this@BookServiceConfirmationActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        Log.d("TAG26363", "mToken:$myToken") // use myToken from any activity

        val bundle=intent.extras!!
        val providerId = bundle.getString("KeyProviderId").toString()
        val categoryId = bundle.getString("KeyCategoryId").toString()
        val bookingDate = bundle.getString("KeyDate").toString()
        val bookingTime = bundle.getString("KeyTime").toString()
        val bookingPeriod = bundle.getString("KeyPeriod").toString()
        val address = bundle.getString("KeyAddress").toString()
        val price = bundle.getString("KeyPrice").toString()
        val uniquePin = bundle.getString("KeyUniquePin").toString()

        Log.d("TAG151515","pid"+providerId)
        Log.d("TAG151515","cid"+categoryId)
        Log.d("TAG151515", "date"+bookingDate)

        Log.d("TAG1563265326","Lat:$lat Long:$long")

        createBookingApiCall(""+providerId,""+categoryId
            ,""+address,""+bookingDate,""+bookingTime
            ,""+bookingPeriod,""+price,""+uniquePin)


    }

    private fun createBookingApiCall(providerId:String,categoryId:String
                                     ,address:String,bookingDate:String,bookingTime: String,
                                     bookingPeriod:String,price: String,uniquePin:String) {

        val createBookingReq= CreateBookingReq(
            ""+address
            ,0
            ,""+categoryId
            ,""+bookingDate
            ,""+bookingTime
            ,""+lat,""+long
            ,""+price,""+providerId
            ,""+bookingPeriod
            ,""+uniquePin)

        BookingApiHelper.createBookingApiCall(this,
            ""+token,createBookingReq){createBookingRes ->

            if(createBookingRes != null) {
                createBookingRes.data.apply {
                    Log.d("TAG626262", "pinIs:$pin")
                    bookingDetailApiCall(_id)
                }
            }
            else{
                finish()
            }

        }

    }



    private fun bookingDetailApiCall(bookingId: String) {
//        binding.lpbLoader.visibility= View.VISIBLE
//        binding.shimmerLoader.visibility= View.VISIBLE

        BookingApiHelper.bookingDetailsApiCall(this,""+token,""+bookingId){bookingDetailRes->
            if(bookingDetailRes != null) {

                bookingDetailRes.data.apply {

                    binding.tvCategory.text=category_name

                    Glide.with(this@BookServiceConfirmationActivity)
                        .load(category_image)
                        .placeholder(R.drawable.loading_gif)
                        .error(R.drawable.img_gray)
                        .into(binding.ivCategory)

                    binding.tvDateValue.text=date
                    binding.tvTotalPriceValue.text= "$price"


                    val locationHelper = LocationHelper(this@BookServiceConfirmationActivity)
                    val location= service_provider.coordinate
                    val address = locationHelper.getAddressFromLocation(location[0], location[1])

                    val arrPin = pin.toString()
                    Log.d("TAG19292", "bookingDetailApiCall: $arrPin")
                    binding.tvPin0.text= arrPin[0].toString()
                    binding.tvPin1.text= arrPin[1].toString()
                    binding.tvPin2.text= arrPin[2].toString()
                    binding.tvPin3.text= arrPin[3].toString()


                    binding.tvPersonEmail.text=""+service_provider.email
                    binding.tvPersonAddress.text=""+address


                    binding.tvPlaceValue.text=""+locationHelper.getAddressFromLocation(lat,long)
                    binding.tvTimeValue.text="$hour $time"
                    binding.tvStatusValue.text=when(booking_status){
                        0->"Initiated"
                        1->"Accepted"
                        2->"Completed"
                        3->"Canceled"
                        else -> ""
                    }

                    service_provider.apply {
                        Glide.with(this@BookServiceConfirmationActivity)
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
                                Intent(this@BookServiceConfirmationActivity, VoiceCallActivity::class.java).apply {
                                    putExtra("KeyPersonDetail", arrPersonDetail)
                                    putExtra("KeyIsComingCall", false)
                                    putExtra("KeyChannelId", CHANNEL_ID)
                                    startActivity(this)
                                }
                            }

                            ivChatBtn.setOnClickListener {
                                val intent= Intent(this@BookServiceConfirmationActivity, ChatActivity::class.java)
                                intent.putExtra("KeyPersonDetail",arrPersonDetail)
                                startActivity(intent)
                            }
                        }
                    }
                }
            }
            else{
//                binding.lpbLoader.visibility= View.INVISIBLE
//                binding.shimmerLoader.visibility= View.GONE
                finish()
            }

        }
    }



    

    
}