package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.yallaseva.R
import com.yallaseva.databinding.ActivityBookServiceBinding
import com.yallaseva.ui.fragments.BookServiceDateFragment
import com.yallaseva.utils.SharedPreferencesHelper

class BookServiceActivity :BaseActivity() {
    lateinit var binding: ActivityBookServiceBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper



    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityBookServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@BookServiceActivity,this, ContextCompat.getDrawable(
                this@BookServiceActivity,R.drawable.login_arrow_back))
            setOnClickListener {
                finish()
            }
        }


        binding.ivNotificationBtn.apply {
            background=createRippleDrawable(this@BookServiceActivity,this,ContextCompat.getDrawable(
                this@BookServiceActivity,R.drawable.home_notification_ic
            ))
            setOnClickListener {
                when(loginAndSetProfileStatus(sharedPreferencesHelper)){
                    200->startActivity(Intent(this@BookServiceActivity,NotificationActivity::class.java))
                    300->startActivity(Intent(this@BookServiceActivity,SetProfileActivity::class.java))
                    400->startActivity(Intent(this@BookServiceActivity,LoginActivity::class.java))
                }
            }
        }

        replaceFragment(BookServiceDateFragment())


    }

    private fun replaceFragment(fragment: Fragment) {
        val bundle=Bundle().apply {
            putString("KeyCategoryId", ""+intent.getStringExtra("KeyCategoryId"))
            putString("KeyCategoryImg", ""+intent.getStringExtra("KeyCategoryImg"))
            putString("KeyCategoryName", ""+intent.getStringExtra("KeyCategoryName"))
        }
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.flBookService, fragment)
            .commit()
    }


}