package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.yallaseva.R
import com.yallaseva.databinding.ActivityHomeBinding
import com.yallaseva.ui.fragments.HomeBookingFragment
import com.yallaseva.ui.fragments.HomePageFragment
import com.yallaseva.ui.fragments.HomeProfileFragment
import com.yallaseva.ui.fragments.HomeSearchFragment
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.HomeApiHelper
import np.com.susanthapa.curved_bottom_navigation.CbnMenuItem

class HomeActivity : BaseActivity() {
    lateinit var binding: ActivityHomeBinding
    private lateinit var sharedPreferencesHelper:SharedPreferencesHelper
//    lateinit var notificationViewModel:NotificationViewModel
    var token=""
    var userId=""

    override fun onResume() {
        super.onResume()

        val isAlreadyLoggedIn=sharedPreferencesHelper.getString("KeyIsAlreadyLoggedIn","false")
        val isProfileSetupDone=sharedPreferencesHelper.getString("KeyIsProfileSetupDone","false")

        if(isAlreadyLoggedIn=="true" && isProfileSetupDone=="true")
            allNotificationApiCall()
    }
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        fullScreenOnly()
        checkNotificationPermission()

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(
this)
        token=sharedPreferencesHelper.getString("KeyToken","")
        userId=sharedPreferencesHelper.getString("KeyUserId","")

        val isLocationSaved=sharedPreferencesHelper.getBoolean("KeyIsLocationSaved",true)
        if(!isLocationSaved){
            Log.d("MyTAG","Location not saved.")
            getLocation()
        }
        else{
            Log.d("MyTAG","Location already saved.")
        }



        val userLat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0")
        val userLong=sharedPreferencesHelper.getString("KeyCurrentLong","0.0")
        val userLocation=sharedPreferencesHelper.getString("KeyCurrentLocation","")
        val userCity=sharedPreferencesHelper.getString("KeyCurrentCity","")
        val userCountry=sharedPreferencesHelper.getString("KeyCurrentCountry","")

        Log.d("TAG12122", "$userCity, $userCountry")
        binding.tvCityCountry.text="$userCity, $userCountry".toString()


        binding.ivNotificationBtn.apply {
            background=createRippleDrawable(this@HomeActivity,this,ContextCompat.getDrawable(
                this@HomeActivity,R.drawable.home_notification_ic
            ))
            setOnClickListener {
                when(loginAndSetProfileStatus(sharedPreferencesHelper)){
                    200->startActivity(Intent(this@HomeActivity,NotificationActivity::class.java))
                    300->startActivity(Intent(this@HomeActivity,SetProfileActivity::class.java))
                    400->startActivity(Intent(this@HomeActivity,LoginActivity::class.java))
                }

            }
        }

        val menuItems = arrayOf(
            CbnMenuItem(
                R.drawable.ic_immediate,
                R.drawable.ic_immediate_avd_vector),
            CbnMenuItem(
                R.drawable.ic_house,
                R.drawable.ic_house_avd_vector),
            CbnMenuItem(
                R.drawable.ic_booking,
                R.drawable.ic_booking_avd_vector),
            CbnMenuItem(
                R.drawable.ic_profile,
                R.drawable.ic_profile_avd_vector)
        )

        binding.navView.selectedColor=ContextCompat.getColor(this,R.color.app_blue)


//        binding.navView.navBackgroundColor
        binding.navView.setMenuItems(menuItems, 1)
        replaceFragment(HomePageFragment())

        binding.navView.setOnMenuItemClickListener { cbnMenuItem, index ->
            // handle your own navigation here

            when (index) {
                0 -> replaceFragment(HomeSearchFragment())
                1 -> replaceFragment(HomePageFragment())
                2 -> replaceFragment(HomeBookingFragment())
                3 -> replaceFragment(HomeProfileFragment())

            }
        }


    }

    fun fromBookingFrag(){

        binding.navView.onMenuItemClick(1)
//        replaceFragment(HomePageFragment())
    }



    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.flHome, fragment)
            .commit()
    }


    private fun allNotificationApiCall() {

        HomeApiHelper.allNotificationApiCall(this,""+token,""+1,""+10)
        { allNotificationRes->

            if(allNotificationRes!=null){

                Log.d("MyTAG", "allNotificationApiCall: ${allNotificationRes?.message}")

                val allNotification= allNotificationRes?.data


                val totalNotifications=allNotification?.unread_count
                Log.d("TAG9459845", "Total Notification=: ${totalNotifications}")

                if(totalNotifications in 1..9) {
                    binding.tvUnreadNotifyCount.text=totalNotifications.toString()
                    binding.tvUnreadNotifyCount.visibility= View.VISIBLE
                    //                        showNotification("Unread Notification",n.title)
                }
                else if(totalNotifications != null) {
                    if(totalNotifications>9){
                        binding.tvUnreadNotifyCount.text="9+"
                        binding.tvUnreadNotifyCount.visibility= View.VISIBLE
                    } else{
                        binding.tvUnreadNotifyCount.visibility= View.GONE
                    }
                }

            }
            else{

            }
        }

    }



}