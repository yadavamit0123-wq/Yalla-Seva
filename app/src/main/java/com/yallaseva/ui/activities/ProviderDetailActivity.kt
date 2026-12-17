package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.appbar.AppBarLayout
import com.yallaseva.R
import com.yallaseva.adapters.RvCategoriesSpecificListAdapter
import com.yallaseva.adapters.RvReviewListAdapter2
import com.yallaseva.adapters.RvStaggeredPicturesAdapter
import com.yallaseva.adapters.SliderAdapter
import com.yallaseva.databinding.ActivityProviderDetailBinding
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.models_api.listing.provider_details.res.Picture
import com.yallaseva.models_api.listing.provider_details.res.ProviderReview
import com.yallaseva.models_api.listing.provider_details.res.ReviewCount
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.utils.LocationHelper
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.ProviderDetailViewModel

class ProviderDetailActivity : BaseActivity() {
    lateinit var binding: ActivityProviderDetailBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper
    lateinit var providerDetailViewModel: ProviderDetailViewModel

    var arrListPictures=ArrayList<Picture>()
    var token=""

    private var currentIndex = 0
    private val arrSliderImages = ArrayList<String>()

    var arrListReviews=ArrayList<ProviderReview>()
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityProviderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreenOnly()
        checkNotificationPermission()


        // Assuming you have ivProviderPic reference from your layout binding

// Initial values for scaling and alpha
        val initialScale = 1.0f
        val finalScale = 0.5f
//        val initialAlpha = 1.0f
//        val finalAlpha = 0.0f

        var isShow = false
        var scrollRange = -1

        binding.appBarLayout.addOnOffsetChangedListener(AppBarLayout.OnOffsetChangedListener { appBarLayout, verticalOffset ->
            if (scrollRange == -1) {
                scrollRange = appBarLayout.totalScrollRange
            }

            val collapsedPercentage = -verticalOffset / scrollRange.toFloat()

            // Apply scaling and alpha based on the collapsed percentage
            val scale = initialScale + (finalScale - initialScale) * collapsedPercentage
            Log.d("TAG858585", "onCreate: $collapsedPercentage")
            var topMargin = collapsedPercentage*30
            var topMarginNested = (1-collapsedPercentage)*200

            // Apply scale and alpha to the imageView
//            binding.ivProviderPic.apply {
//                scaleX = scale
//                scaleY = scale
////                alpha = alpha
//            }

            val params = binding.ivProviderPic.layoutParams as ViewGroup.MarginLayoutParams
            val topMarginInPixels = topMargin
            params.topMargin = topMarginInPixels.toInt()
            binding.ivProviderPic.layoutParams = params

            val params2 = binding.nestedView.layoutParams as ViewGroup.MarginLayoutParams
            val topMarginInPixels2 = topMarginNested
            params2.topMargin = (-1)*topMarginInPixels2.toInt()
            binding.ivProviderPic.layoutParams = params

            // Determine the text color change based on the AppBarLayout state
            if (collapsedPercentage < 0.8) {
                // Fully expanded
                binding.tvActionBarTitle.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            } else {
                // Collapsed or in-between
                binding.tvActionBarTitle.setTextColor(ContextCompat.getColor(this, android.R.color.black))
            }
        })


        binding.ratingStar.isEnabled=false
        binding.sbRatingPercent1.isEnabled=false
        binding.sbRatingPercent2.isEnabled=false
        binding.sbRatingPercent3.isEnabled=false
        binding.sbRatingPercent4.isEnabled=false
        binding.sbRatingPercent5.isEnabled=false
        //binding.ratingBar.rating=4.0f

        sharedPreferencesHelper= SharedPreferencesHelper.getInstance(this)
        providerDetailViewModel= ViewModelProvider(this).get(ProviderDetailViewModel::class.java)
        token=sharedPreferencesHelper.getString("KeyToken","")

        setupRecyclerView()



        val minPrice=intent.getStringExtra("KeyMinPrice").toString()
        binding.tvStartingCost.text=minPrice
        val providerDetail = intent.getParcelableExtra("KeyProviderDetails") as? ProviderDetails

        Log.d("TAG14177", "PersonDetail\n: $providerDetail")

        Log.d("MyTAG", "providerId::${providerDetail?._id}")

        if(providerDetail != null) {
            providerDetailApiCall(token,providerDetail._id)
        }

        binding.rvReviewMessages2.layoutManager=LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvReviewMessages2.adapter= RvReviewListAdapter2(this, mutableListOf())


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@ProviderDetailActivity,this, ContextCompat.getDrawable(
                this@ProviderDetailActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.apply {
            tvViewMoreReviews.apply {
                background=createRippleRadiusDrawable(context,this,null,10)
                setOnClickListener {
                    val intent= Intent(this@ProviderDetailActivity,AllReviewsActivity::class.java)
                    intent.putExtra("KeyProviderId",""+providerDetail?._id)
                    startActivity(intent)
                }
            }
        }

        val providerName=""+providerDetail?.first_name+" "+providerDetail?.last_name
        binding.tvPersonName.setText(providerName)

        Glide.with(this)
            .load(providerDetail?.userImg)
            .placeholder(R.drawable.loading_gif)
            .error(if (providerDetail?.gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
            .into(binding.ivProviderPic)


        binding.apply {
            ivProviderPic.apply {
                setOnClickListener {
                    showProfilePicDialog(this@ProviderDetailActivity,this,
                        ""+providerDetail?.userImg,""+providerDetail?.gender)
                }
            }
        }

        if(arrSliderImages.isEmpty()){
            arrSliderImages.add("https://yallas-bucket.s3.ap-south-1.amazonaws.com/androidImages/tmp_image_file_17307266053262087980362691371049.png")
            arrSliderImages.add("https://yallas-bucket.s3.ap-south-1.amazonaws.com/androidImages/tmp_image_file_17307266053262087980362691371049.png")
            arrSliderImages.add("https://yallas-bucket.s3.ap-south-1.amazonaws.com/androidImages/tmp_image_file_17307266053262087980362691371049.png")
        }
        val viewPager = binding.viewPager
        val sliderAdapter = SliderAdapter(this, arrSliderImages)
        viewPager.adapter = sliderAdapter

        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                viewPager.setCurrentItem(currentIndex, true)
                currentIndex = (currentIndex + 1) % arrSliderImages.size
                handler.postDelayed(this, 5000) // Set delay here as per your requirement
            }
        }
        handler.postDelayed(runnable, 0) // Set initial delay as per your requirement

        binding.btnOfferBid.setOnClickListener {
            val uniquePin = generateFourDigitPin()

            val providerDetails = intent.getParcelableExtra("KeyProviderDetails") as? ProviderDetails
            val minPrice=intent.getStringExtra("KeyMinPrice").toString()
            val bundle = intent.extras!!

            var newBundle=Bundle().apply {
                putString("KeyCategoryId", ""+bundle.getString("KeyCategoryId").toString())
                putString("KeyCategoryImg", ""+bundle.getString("KeyCategoryImg").toString())
                putString("KeyCategoryName", ""+bundle.getString("KeyCategoryName").toString())
                putString("KeyDate", ""+bundle.getString("KeyDate").toString())
                putString("KeyTime", ""+bundle.getString("KeyTime").toString())
                putString("KeyPeriod", ""+bundle.getString("KeyPeriod").toString())
                putString("KeyAddress", ""+bundle.getString("KeyAddress").toString())
                putParcelable("KeyProviderDetails",providerDetails)
                putString("KeyUniquePin",""+uniquePin)
            }

            val intent= Intent(this@ProviderDetailActivity, ChatActivity::class.java)
            intent.putExtra("fromBookingFlow",true)
            intent.putExtras(newBundle)
            intent.putExtra("KeyMinPrice", ""+minPrice)
            startActivity(intent)
        }


    }



    fun providerDetailApiCall(token:String, providerId:String){
        binding.lpbLoader.visibility=View.VISIBLE

        providerDetailViewModel.providerDetailLiveData.observe(this, Observer{ providerDetailRes->
            Log.d("MyTAG", "providerDetailApiCall: ${providerDetailRes?.message}")
            val personalDetail=providerDetailRes?.data!!
            val professionalDetail=providerDetailRes?.data?.proffesion_detail!!
            arrListPictures.clear()
            arrListPictures=professionalDetail.pictures

            if(arrListPictures.size>0){
                val arrImg= ArrayList<String>()
                arrListPictures.forEach {
                    arrImg.add(it.image)
                }
                val viewPager = binding.viewPager
                val sliderAdapter = SliderAdapter(this, arrImg)
                viewPager.adapter = sliderAdapter

                val handler = Handler(Looper.getMainLooper())
                val runnable = object : Runnable {
                    override fun run() {
                        viewPager.setCurrentItem(currentIndex, true)
                        currentIndex = (currentIndex + 1) % arrListPictures.size
                        handler.postDelayed(this, 5000) // Set delay here as per your requirement
                    }
                }
                handler.postDelayed(runnable, 0) // Set initial delay as per your requirement

            }
            val locationHelper = LocationHelper(this)
            val location=personalDetail.location.coordinates
            val address = locationHelper.getAddressFromLocation(location[0], location[1])

            val reviewCountArray = personalDetail.review_count
            val totalReview=personalDetail.total_review

            if(totalReview!=0){
                binding.tvNoData.visibility=View.GONE
                setReviewBarValue(reviewCountArray,totalReview)
            }
            else{
                binding.tvNoData.visibility=View.VISIBLE
            }

            val arrListCategories = professionalDetail.category // TODO: check here
            if(arrListCategories?.isEmpty() == true){
                binding.tvNoData.visibility=View.VISIBLE
            }
            else{
                binding.tvNoData.visibility=View.GONE
            }

            // Append new data to the adapter
            (binding.rvCategories.adapter as? RvCategoriesSpecificListAdapter)?.apply {
                clearAll()
                addAll(arrListCategories)
            }


            binding.ratingStar.rating= professionalDetail.rating.toFloat()
            binding.ratingStarSmall.rating= professionalDetail.rating.toFloat()
            binding.tvRatingValue.text= professionalDetail.rating.toFloat().toString()



            binding.tvTotalReview.text= totalReview.toString()
            binding.tvTotalReviewSmall.text= totalReview.toString()
            binding.tvReviewCount.text= totalReview.toString()



            // Update UI with the address
            binding.tvAddress.text = address

            binding.tvBio.text=professionalDetail.bio
            //binding.tvExperience.text="${professionalDetail.experience} Year"
            professionalDetail.experience.apply {
                binding.tvExperience.text=if(this>1) "$this Years" else "$this Year"
            }

            (binding.rvStaggeredPictures.adapter as RvStaggeredPicturesAdapter).addAll(arrListPictures)
            Log.d("TAG13112", "arr="+arrListPictures.size)

            arrListReviews.clear()
            arrListReviews=personalDetail.provider_reviews

            (binding.rvReviewMessages2.adapter as RvReviewListAdapter2).addAll(arrListReviews)


            binding.lpbLoader.visibility=View.INVISIBLE

        })
        providerDetailViewModel.errorLiveData.observe(this,Observer{errorMessage->
            Log.d("MyTAG", "providerDetailApiCall: $errorMessage")


            binding.lpbLoader.visibility=View.INVISIBLE
        })


        providerDetailViewModel.providerDetailData(token,providerId)
    }

    private fun setupRecyclerView() {
        val layoutManager= StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.HORIZONTAL)
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS)
        binding.rvStaggeredPictures.layoutManager=layoutManager
//        binding.rvStaggeredPictures.layoutManager=LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false)

        binding.rvStaggeredPictures.adapter=RvStaggeredPicturesAdapter(this, mutableListOf())


        binding.rvCategories.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        binding.rvCategories.adapter = RvCategoriesSpecificListAdapter(this@ProviderDetailActivity, mutableListOf())
    }

    private fun setReviewBarValue(reviewCountArray: ArrayList<ReviewCount>, totalReview: Int) {


        binding.apply {



            val reviewCountMap = mutableMapOf<Int, Int>()

            for (review in reviewCountArray) {
                reviewCountMap[review.rating.toInt()] = review.count
            }

            for (i in 1..5) {
                if (!reviewCountMap.containsKey(i)) {
                    reviewCountMap[i] = 0
                }
            }

            Log.d("TAG46643738", "reviewArray:$reviewCountMap")

            val ratingPercent1= (((reviewCountMap.get(1)!!)*100)/totalReview)
            val ratingPercent2= (((reviewCountMap.get(2)!!)*100)/totalReview)
            val ratingPercent3= (((reviewCountMap.get(3)!!)*100)/totalReview)
            val ratingPercent4= (((reviewCountMap.get(4)!!)*100)/totalReview)
            val ratingPercent5= (((reviewCountMap.get(5)!!)*100)/totalReview)
            Log.d("TAG5252", "${reviewCountMap.get(1)} $totalReview "+ratingPercent1)
            Log.d("TAG5252", "${reviewCountMap.get(2)} $totalReview "+ratingPercent2)
            Log.d("TAG5252", "${reviewCountMap.get(3)} $totalReview "+ratingPercent3)
            Log.d("TAG5252", "${reviewCountMap.get(4)} $totalReview "+ratingPercent4)
            Log.d("TAG5252", "${reviewCountMap.get(5)} $totalReview "+ratingPercent5)

            sbRatingPercent1.progress= ratingPercent1
            sbRatingPercent2.progress= ratingPercent2
            sbRatingPercent3.progress= ratingPercent3
            sbRatingPercent4.progress= ratingPercent4
            sbRatingPercent5.progress= ratingPercent5

            tvRatingPercent1.text= "$ratingPercent1%"
            tvRatingPercent2.text= "$ratingPercent2%"
            tvRatingPercent3.text= "$ratingPercent3%"
            tvRatingPercent4.text= "$ratingPercent4%"
            tvRatingPercent5.text= "$ratingPercent5%"
        }
    }

    

    
}