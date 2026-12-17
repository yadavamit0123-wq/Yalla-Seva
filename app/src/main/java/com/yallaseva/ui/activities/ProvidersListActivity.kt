package com.yallaseva.ui.activities

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.yallaseva.R
import com.yallaseva.adapters.CategoriesSpecificListAdapter
import com.yallaseva.adapters.RvServiceProvidersAdapter
import com.yallaseva.adapters.SliderAdapter
import com.yallaseva.databinding.ActivityProvidersListBinding
import com.yallaseva.databinding.LayoutCategoryListDialogBinding
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.ProviderApiHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProvidersListActivity : BaseActivity(), RvServiceProvidersAdapter.ProviderClickListener ,CategoriesSpecificListAdapter.CategoryClickListener{
    lateinit var binding:ActivityProvidersListBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    var token=""
    var lat=0.0
    var long=0.0

    var categoryId=""
    var categoryImg=""
    var categoryName=""
    var bookingDate=""
    var bookingTime=""
    var bookingPeriod=""
    var address=""

    var arrListProviders=ArrayList<ProviderDetails>()
    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 10

    private var currentIndex = 0
    private val arrSliderImages = ArrayList<String>()

    override fun onResume() {
        super.onResume()

        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkUtils.askToEnableInternet(this)
        } else {
            // Internet connection is available, proceed with your logic
            allProvidersApiCall()

        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityProvidersListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreenOnly()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()

        val bundle = intent.extras

        // Check if the Bundle is not null
        if (bundle != null) {
            // Retrieve data from the Bundle
            categoryId = bundle.getString("KeyCategoryId").toString()
            categoryId = if(""+categoryId=="null") "" else categoryId
            categoryImg = bundle.getString("KeyCategoryImg").toString()
            categoryName = bundle.getString("KeyCategoryName").toString()

            Log.d("TAG8589494", "cid:$categoryId cN:$categoryName cI:$categoryImg")

            bookingDate = bundle.getString("KeyDate").toString()
            bookingTime = bundle.getString("KeyTime").toString()
            bookingPeriod = bundle.getString("KeyPeriod").toString()
            address = bundle.getString("KeyAddress").toString()

        }

        setupRecyclerView()

        val swipeRefreshLayout: SwipeRefreshLayout = binding.swipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }


        binding.rvProviders.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        if (!isLoading && currentPage < totalPage) {
                            if (!NetworkUtils.isInternetAvailable(this@ProvidersListActivity)) {
                                NetworkUtils.askToEnableInternet(this@ProvidersListActivity)
                            } else {
                                isLoading = true
                                currentPage++
                                binding.pbLoaderBottom.visibility = View.VISIBLE
                                loadMoreData()
                            }
                        }
                    }
                }
            }
        })





        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@ProvidersListActivity,this, ContextCompat.getDrawable(
                this@ProvidersListActivity, R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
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




        binding.ivSearchIcon.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(this@ProvidersListActivity)) {
                NetworkUtils.askToEnableInternet(this@ProvidersListActivity)
            } else {
                allProvidersApiCall()
            }
        }
        binding.etSearchProviders.doOnTextChanged { text, start, before, count ->
            if (!NetworkUtils.isInternetAvailable(this@ProvidersListActivity)) {
                NetworkUtils.askToEnableInternet(this@ProvidersListActivity)
            } else {
                allProvidersApiCall()
            }
        }

        binding.etSearchProviders.onSearch{}

    }




    private fun allProvidersApiCall() {
        currentPage=1
        Log.d("TAG784384",""+currentPage)
        binding.lpbLoader.visibility=View.VISIBLE

        ProviderApiHelper.allProvidersApiCall(this,""+token,""+currentPage,""+limit,
            ""+categoryId,""+binding.etSearchProviders.text.toString()){ allProviderRes->
            if(allProviderRes!=null){
                arrListProviders.clear()
                val allProviderData = allProviderRes?.data?.result
                if(allProviderData != null) {
                    if(allProviderData.isNotEmpty()) {
                        arrListProviders = allProviderData
                    }
                }

                if(arrListProviders.isNotEmpty()){
                    binding.tvNoData.visibility=View.GONE
                }
                else{
                    binding.tvNoData.visibility=View.VISIBLE
                }

                (binding.rvProviders.adapter as?
                        RvServiceProvidersAdapter)?.apply {
                    clearAll() // Clear existing data in the adapter
                    addAll(arrListProviders) // Add new data to the adapter
                }
                val totalCount=(allProviderRes?.data?.count ?: 1)
                totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()
                binding.lpbLoader.visibility =View.INVISIBLE
            }
            else{
                binding.lpbLoader.visibility =View.INVISIBLE
//                binding.tvNoData.visibility=View.VISIBLE
            }
        }
    }



    private fun loadMoreData() {
        binding.pbLoaderBottom.visibility=View.VISIBLE

        ProviderApiHelper.allProvidersApiCall(this,""+token,""+currentPage,""+limit,
            ""+categoryId,""+binding.etSearchProviders.text.toString()){ allProviderRes->
            if(allProviderRes!=null){
                arrListProviders.clear()
                val allProviderData = allProviderRes?.data?.result
                if(allProviderData != null) {
                    if(allProviderData.isNotEmpty()) {
                        arrListProviders = allProviderData
                    }
                }

                (binding.rvProviders.adapter as?
                        RvServiceProvidersAdapter)?.apply {
                    addAll(arrListProviders) // Add new data to the adapter
                }
                isLoading = false
                binding.pbLoaderBottom.visibility = View.GONE
            }
            else{
                isLoading=false
                binding.pbLoaderBottom.visibility = View.GONE
//                binding.tvNoData.visibility=View.VISIBLE
            }
        }


    }

    private fun refreshData() {
        if (!NetworkUtils.isInternetAvailable(this@ProvidersListActivity)) {
            NetworkUtils.askToEnableInternet(this@ProvidersListActivity)
        } else {
            // Reset pagination variables
            currentPage = 1
            totalPage = 1
            isLoading = false

            arrListProviders.clear()

            allProvidersApiCall()
        }
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {

        binding.rvProviders.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        binding.rvProviders.adapter = RvServiceProvidersAdapter(this@ProvidersListActivity, mutableListOf(), this)
    }


    fun EditText.onSearch(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_SEARCH) {
                if (!NetworkUtils.isInternetAvailable(this@ProvidersListActivity)) {
                    NetworkUtils.askToEnableInternet(this@ProvidersListActivity)
                } else {
                    allProvidersApiCall()
                }
            }
            return@setOnEditorActionListener true
        }
    }


    override fun onOfferBidClick(providerDetails: ProviderDetails, min_price: Int) {
        if(categoryId.isNotEmpty()){
            val uniquePin = generateFourDigitPin()
            val newBundle=getNewBundle(providerDetails)

            Log.d("TAG489789", "min_price:$min_price")

            val intent= Intent(this@ProvidersListActivity, ChatActivity::class.java)
            intent.putExtra("fromBookingFlow",true)
            intent.putExtras(newBundle)
            intent.putExtra("KeyMinPrice", ""+min_price)
            intent.putExtra("KeyUniquePin",""+uniquePin)
            startActivity(intent)
            categoryId=""
        }
        else{
            Toast.makeText(this, "Please select a service!", Toast.LENGTH_SHORT).show()
            showCategoryListDialog(providerDetails,"onOfferBidClick")
        }

    }


    override fun onProviderClick(providerDetails: ProviderDetails, min_price: Int) {
        if(categoryId.isNotEmpty()) {
            val newBundle = getNewBundle(providerDetails)

            Log.d("TAG489789", "min_price:$min_price")

            val intent = Intent(this@ProvidersListActivity, ProviderDetailActivity::class.java)
            intent.putExtra("fromBookingFlow", true)
            intent.putExtras(newBundle)
            intent.putExtra("KeyProviderDetails", providerDetails)
            intent.putExtra("KeyMinPrice", ""+min_price)
            startActivity(intent)
            categoryId=""
        }
        else{
            Toast.makeText(this, "Please select a service!", Toast.LENGTH_SHORT).show()
            showCategoryListDialog(providerDetails,"onProviderClick")
        }
    }

    override fun onProfilePicClick(ivPic: ImageView, imageUrl: String, gender: String) {
        showProfilePicDialog(this,ivPic,imageUrl,gender)
    }

    private fun getNewBundle(providerDetails: ProviderDetails): Bundle {
        val bundle = intent.extras
        var categoryIdValue=""+ bundle?.getString("KeyCategoryId").toString()
        var categoryImgValue=""+ bundle?.getString("KeyCategoryImg").toString()
        var categoryNameValue=""+ bundle?.getString("KeyCategoryName").toString()

        var dateValue=""+bundle?.getString("KeyDate").toString()
        var timeValue=""+bundle?.getString("KeyTime").toString()
        var periodValue=""+bundle?.getString("KeyPeriod").toString()
        var address=""+bundle?.getString("KeyAddress").toString()

        if(dateValue=="null"){
            dateValue=getCurrentDate()
        }
        if(timeValue=="null"){
            val (time, period) = getCurrentTime()
            timeValue=time
            periodValue=period.uppercase()
        }
        if(address=="null"){
            address=sharedPreferencesHelper.getString("KeyCurrentLocation","Address")
        }
        if(categoryIdValue=="null"){
            categoryIdValue=categoryId
            categoryImgValue=categoryImg
            categoryNameValue=categoryName
        }


        var newBundle=Bundle().apply {
            putString("KeyCategoryId", categoryIdValue)
            putString("KeyCategoryImg", categoryImgValue)
            putString("KeyCategoryName", categoryNameValue)

            putString("KeyDate", dateValue)
            putString("KeyTime", timeValue)
            putString("KeyPeriod", periodValue)
            putString("KeyAddress", address)
            putParcelable("KeyProviderDetails",providerDetails)

        }
        Log.d("TAG8748743", "getNewBundle: $newBundle")
        return newBundle
    }

    fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val currentDate = Date()
        return dateFormat.format(currentDate)
    }
    fun getCurrentTime(): Pair<String, String> {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val currentTime = Date()
        val formattedTime = timeFormat.format(currentTime)
        val parts = formattedTime.split(" ")
        return Pair(parts[0], parts[1])
    }

    private fun showCategoryListDialog(providerDetails: ProviderDetails,from:String) {
        val builder = AlertDialog.Builder(this)
        //builder.setTitle("Alert!")

        R.layout.layout_category_list_dialog
        val dialogBinding= LayoutCategoryListDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)
        val dialog = builder.create()
        val arrCategories=providerDetails.allServices

        dialogBinding.rvCategories.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        dialogBinding.rvCategories.adapter = CategoriesSpecificListAdapter(this@ProvidersListActivity, mutableListOf(),this,dialog,providerDetails,""+from)

        (dialogBinding.rvCategories.adapter as? CategoriesSpecificListAdapter)?.apply {
            clearAll()
            addAll(arrCategories)
        }


        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()



    }

    override fun onCategoryItemClick(
        serviceId: String,
        serviceName: String,
        serviceImg: String,
        min_price: Int,
        providerDetails: ProviderDetails,
        from: String
    ) {
        categoryId=serviceId
        categoryName=serviceName
        categoryImg=serviceImg
        if(from=="onProviderClick"){
            onProviderClick(providerDetails,min_price)
        }
        else{
            onOfferBidClick(providerDetails,min_price)
        }

    }
}