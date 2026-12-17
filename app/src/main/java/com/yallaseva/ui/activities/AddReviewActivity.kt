package com.yallaseva.ui.activities

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.ActivityAddReviewBinding
import com.yallaseva.models_api.bookings.booking_detail.res.ServiceProvider
import com.yallaseva.models_api.review.add_review.req.AddReviewReq
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.AddReviewViewModel

class AddReviewActivity : BaseActivity() {
    lateinit var binding: ActivityAddReviewBinding
    var providerId=""
    var categoryId=""
    lateinit var token:String
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var addReviewViewModel: AddReviewViewModel
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        providerId = intent.getStringExtra("KeyProviderId").toString()
        categoryId = intent.getStringExtra("KeyCategoryId").toString()
        val providerDetails=(intent.getParcelableExtra("KeyProviderDetails") as? ServiceProvider)!!

        Glide.with(this)
            .load(providerDetails.userImg)
            .placeholder(R.drawable.loading_gif)
            .error(R.drawable.img_gray_male)
            .into(binding.ivProviderPic)

        //binding.tvExperience.text="${providerDetails.experience} Year"
        providerDetails.experience.apply {
            binding.tvExperience.text=if(this>1) "$this Years" else "$this Year"
        }
        binding.tvProviderName.text="${providerDetails.first_name} ${providerDetails.last_name} "



        sharedPreferencesHelper = SharedPreferencesHelper.getInstance(this)
        addReviewViewModel=ViewModelProvider(this).get(AddReviewViewModel::class.java)
        token = sharedPreferencesHelper.getString("KeyToken", "")


        binding.ivBackBtn.apply {
            background = createRippleDrawable(
                this@AddReviewActivity , this, ContextCompat.getDrawable(
                    this@AddReviewActivity , R.drawable.login_arrow_back
                )
            )
            setOnClickListener {
                finish()
            }
        }

        binding.btnComplete.setOnClickListener {

            if(binding.etReview.text.toString().trim().isEmpty()) {

                Toast.makeText(this, "Text is required!", Toast.LENGTH_SHORT).show()
            } else {
                showLoaderWithTextOnButton(binding.clLoaderText, binding.tvLoader, "Adding...", 0)
                binding.btnComplete.text = ""


                addReviewApiCall()
            }
        }
    }

    private fun addReviewApiCall() {


        addReviewViewModel.addReviewLiveData.observe(this, Observer { addReviewRes ->
            Log.d("MyTAG", ""+addReviewRes?.message)

            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnComplete.text="Complete"

            Toast.makeText(this, "Review added.", Toast.LENGTH_SHORT).show()
            finish()
        })

        addReviewViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Log.d("MyTAG", "Error: "+errorMessage)
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnComplete.text="Complete"
            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        // Trigger API call
        val addReviewReq= AddReviewReq(""+categoryId,
            binding.ratingBar.rating.toInt(),
            ""+binding.etReview.text.toString().trim(),
            ""+providerId)
        addReviewViewModel.addReviewData(token,addReviewReq)

    }
}