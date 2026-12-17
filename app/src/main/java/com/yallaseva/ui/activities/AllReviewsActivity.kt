package com.yallaseva.ui.activities

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.yallaseva.R
import com.yallaseva.adapters.RvReviewListAdapter
import com.yallaseva.databinding.ActivityAllReviewsBinding
import com.yallaseva.models_api.listing.all_reviews.res.ReviewDetail
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.service_provider_details.AllReviewViewModel

class AllReviewsActivity : BaseActivity() {
    lateinit var binding: ActivityAllReviewsBinding
    var arrListReviews=ArrayList<ReviewDetail>()
    lateinit var allReviewViewModel: AllReviewViewModel
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper
    var token=""
    var providerId=""
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityAllReviewsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        allReviewViewModel=ViewModelProvider(this).get(AllReviewViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

        providerId= intent.getStringExtra("KeyProviderId").toString()

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@AllReviewsActivity ,this, ContextCompat.getDrawable(
                this@AllReviewsActivity ,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        setupRecyclerView()
        allReviewApiCall()






    }

    private fun setupRecyclerView(){
        binding.rvReviewMessages.layoutManager=
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false)
        binding.rvReviewMessages.adapter= RvReviewListAdapter(this, mutableListOf())
    }

    private fun allReviewApiCall() {

        allReviewViewModel.allReviewLiveData.observe(this,Observer{allReviewRes->
            Log.d("MyTAG", "allReviewApiCall: ${allReviewRes?.message}")

            val allReviewData=allReviewRes?.data
            if(allReviewData != null) {
                arrListReviews=allReviewData.result
            }
            if(allReviewRes?.data?.total_count == 0){
                binding.tvNoReview.visibility= View.VISIBLE
            }
            else{
                binding.tvNoReview.visibility= View.GONE
            }
            (binding.rvReviewMessages.adapter as RvReviewListAdapter).addAll(arrListReviews)

        })
        allReviewViewModel.errorLiveData.observe(this, Observer{ errorMessage->
            Log.d("MyTAG", "AllReviewApiCall: $errorMessage")


            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()
        })


        allReviewViewModel.allReviewData(token,"1","10",""+providerId)
    }

    




}