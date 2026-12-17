package com.yallaseva.ui.activities.about_app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.animation.AnimationUtils
import androidx.annotation.RequiresApi
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import com.yallaseva.R
import com.yallaseva.databinding.ActivitySplashScreenBinding
import com.yallaseva.ui.activities.BaseActivity
import com.yallaseva.ui.activities.HomeActivity
import com.yallaseva.utils.SharedPreferencesHelper

class SplashScreenActivity :  BaseActivity() {
    lateinit var binding: ActivitySplashScreenBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        fullScreenOnly()
        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)


        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.decorView.setOnApplyWindowInsetsListener { view, windowInsets ->
            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
            view.onApplyWindowInsets(windowInsets)
        }

        Handler().postDelayed({
            binding.ivSplash.isVisible=true

            //loading our custom made animations
            val animation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            //starting the animation
            binding.ivSplash.startAnimation(animation)

        },500)

        Handler().postDelayed({



            val isTutorialReadOrSkipped=sharedPreferencesHelper.getString("KeyIsTutorialReadOrSkipped","unread")
            val isLocationEnabled=sharedPreferencesHelper.getString("KeyIsLocationEnabled","false")
            if (isTutorialReadOrSkipped.toString()=="read" || isTutorialReadOrSkipped.toString()=="skipped" )
            {
                if(isLocationEnabled=="true"){
                    val intent= Intent(this@SplashScreenActivity, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                else{
                    val intent= Intent(this@SplashScreenActivity, EnableLocationActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
            else{
                val intent= Intent(this@SplashScreenActivity, TutorialActivity::class.java)
                startActivity(intent)
                finish()
            }
        },2500)
    }



}