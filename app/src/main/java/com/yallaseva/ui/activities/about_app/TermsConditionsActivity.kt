package com.yallaseva.ui.activities.about_app

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallaseva.R
import com.yallaseva.databinding.ActivityTermsConditionsBinding
import com.yallaseva.ui.activities.BaseActivity
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.view_models.api_helpers.LoginApiHelper

class TermsConditionsActivity : BaseActivity() {
    lateinit var binding: ActivityTermsConditionsBinding
//    lateinit var cmsViewModel: CmsViewModel

    override fun onResume() {
        super.onResume()

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {
            // Internet connection is available, proceed with your logic
            termsConditionApiCall("termsAndconditions")

        }
    }
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityTermsConditionsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

//        cmsViewModel=ViewModelProvider(this).get(CmsViewModel::class.java)

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@TermsConditionsActivity,this,ContextCompat.getDrawable(
                this@TermsConditionsActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }


    }

    private fun termsConditionApiCall(search: String) {
        binding.lpbLoader.visibility= View.VISIBLE
        binding.shimmerLayout.startShimmer()

        LoginApiHelper.cmsApiCall(this,""+search){ cmsRes->
            if(cmsRes!=null){
                Log.d("MyTAG", "termsConditionApiCall: ${cmsRes?.message}")

                val content = cmsRes?.data?.discription.toString().trim()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    binding.tvText.setText(Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY));
                } else
                    binding.tvText.setText(Html.fromHtml(content))


                binding.lpbLoader.visibility= View.INVISIBLE
                binding.shimmerLayout.hideShimmer()

            }
            else{

            }
        }

    }
}