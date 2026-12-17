package com.yallaseva.ui.activities

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.PhoneNumberUtils
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.yallaseva.R
import com.yallaseva.adapters.CategoriesSpecificListAdapter
import com.yallaseva.adapters.RvProvidersPhonebookAdapter
import com.yallaseva.databinding.ActivityProvidersPhoneBookBinding
import com.yallaseva.databinding.LayoutCategoryListDialogBinding
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.models_api.search.ProviderConnectReq
import com.yallaseva.models_api.search.ProviderSearchReq
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.ui.activities.agora.VoiceCallActivity
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.ProviderApiHelper
import com.yallaseva.view_models.api_helpers.ProviderSearchApi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ProvidersPhoneBookActivity : BaseActivity() 
    ,RvProvidersPhonebookAdapter.ProviderClick ,
    CategoriesSpecificListAdapter.CategoryClickListener {
    lateinit var binding: ActivityProvidersPhoneBookBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    var token=""
    var lat=0.0
    var long=0.0


    var categoryId=""
    var categoryImg=""
    var categoryName=""
    companion object {
        private const val REQUEST_CALL_PHONE_PERMISSION = 1
    }

    var arrListProviders=ArrayList<ProviderDetails>()
    private var searchId = ""
    private var lastRequestId = ""
    private var paidSearchMode = false
    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 10

    override fun onResume() {
        super.onResume()
        if (paidSearchMode) return
        if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
            NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
        } else {
            allProvidersApiCall()
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityProvidersPhoneBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()


        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        token=sharedPreferencesHelper.getString("KeyToken","")
        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()

        categoryId=intent.getStringExtra("KeyCategoryId").toString()
        categoryId = if(""+categoryId=="null") "" else categoryId
        categoryImg=intent.getStringExtra("KeyCategoryImg").toString()
        categoryName=intent.getStringExtra("KeyCategoryName").toString()


        setupRecyclerView()
        val swipeRefreshLayout: SwipeRefreshLayout = binding.swipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }

        binding.rvProvidersPhonebook.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
                            NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
                        } else {
                            isLoading = true
                            currentPage++
                            binding.pbLoaderBottom.visibility = View.VISIBLE
                            loadMoreData()
                        }
                    }
                }
            }
        })


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@ProvidersPhoneBookActivity,this, ContextCompat.getDrawable(
                this@ProvidersPhoneBookActivity,R.drawable.login_arrow_back))
            setOnClickListener {
                finish()
            }
        }

        binding.ivSearchIcon.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
                NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
            } else {
                allProvidersApiCall()
            }
        }
        binding.etSearchProviders.doOnTextChanged { text, start, before, count ->
            if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
                NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
            } else {
                allProvidersApiCall()
            }
        }

        binding.etSearchProviders.onSearch{}

        ProviderSearchApi.setting(this, token) { res ->
            val charge = res?.data?.searchCharge
            if (charge != null) binding.tvShowNumbers.text = "Show nearby numbers · ₹${charge.toInt()}"
        }
        binding.tvShowNumbers.setOnClickListener {
            if (categoryId.isEmpty()) {
                Toast.makeText(this, "Please select a service", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (lat == 0.0 && long == 0.0) {
                Toast.makeText(this, "Please set your location", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lastRequestId = UUID.randomUUID().toString()
            searchNearby(lastRequestId)
        }
    }

    private fun searchNearby(requestId: String) {
        binding.lpbLoader.visibility = View.VISIBLE
        val area = sharedPreferencesHelper.getString("KeyCurrentAddress", "")
        ProviderSearchApi.search(this, token, ProviderSearchReq(requestId, categoryId, lat, long, area)) { res ->
            binding.lpbLoader.visibility = View.INVISIBLE
            binding.swipeRefreshLayout.isRefreshing = false
            val data = res?.data
            if (data?.lowBalance == true) {
                Toast.makeText(this, res.message ?: "Wallet balance is low", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, WalletActivity::class.java))
                return@search
            }
            if (res == null || res.status_code != 1) {
                Toast.makeText(this, res?.message ?: "Could not search providers", Toast.LENGTH_SHORT).show()
                return@search
            }
            val result = data?.result ?: arrayListOf()
            searchId = data?.searchId ?: ""
            paidSearchMode = searchId.isNotEmpty()
            arrListProviders = result
            binding.tvNoData.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
            (binding.rvProvidersPhonebook.adapter as? RvProvidersPhonebookAdapter)?.apply {
                clearAll()
                addAll(result)
            }
            currentPage = 1
            totalPage = 1
            if (result.isEmpty()) Toast.makeText(this, res.message ?: "No provider found nearby", Toast.LENGTH_SHORT).show()
        }
    }


    private fun allProvidersApiCall() {
        paidSearchMode = false
        searchId = ""
        currentPage=1
        binding.lpbLoader.visibility=View.VISIBLE

        ProviderApiHelper.allProvidersApiCall(this,""+token,""+currentPage,""+limit,
            ""+categoryId,""+binding.etSearchProviders.text.toString()){ allProviderRes->
            if(allProviderRes!=null){

                arrListProviders.clear()
                val allProviderData= allProviderRes?.data?.result
                if(allProviderData != null) {
                    if(allProviderData.isNotEmpty()) {
                        Log.d("TAG723727", "not null: ${allProviderRes?.data?.result}")
                        arrListProviders=allProviderData
                    }
                }

                if(arrListProviders.isNotEmpty()){
                    binding.tvNoData.visibility= View.GONE
                }
                else{
                    binding.tvNoData.visibility= View.VISIBLE
                }

                (binding.rvProvidersPhonebook.adapter as?
                        RvProvidersPhonebookAdapter)?.apply {
                    clearAll() // Clear existing data in the adapter
                    addAll(arrListProviders) // Add new data to the adapter
                }
                val totalCount=(allProviderRes?.data?.count ?: 1)
                totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()
                binding.lpbLoader.visibility = View.INVISIBLE

            }
            else{
                binding.lpbLoader.visibility =View.INVISIBLE
//                binding.tvNoData.visibility=View.VISIBLE
            }
        }


    }

    private fun loadMoreData() {
        if (paidSearchMode) {
            isLoading = false
            binding.pbLoaderBottom.visibility = View.GONE
            return
        }
        binding.pbLoaderBottom.visibility=View.VISIBLE

        ProviderApiHelper.allProvidersApiCall(this,""+token,""+currentPage,""+limit,
            ""+categoryId,""+binding.etSearchProviders.text.toString()){ allProviderRes->
            if(allProviderRes!=null){

                arrListProviders.clear()
                val allProviderData= allProviderRes?.data?.result
                if(allProviderData != null) {
                    if(allProviderData.isNotEmpty()) {
                        Log.d("TAG723727", "not null: ${allProviderRes?.data?.result}")
                        arrListProviders=allProviderData
                    }
                }

                (binding.rvProvidersPhonebook.adapter as?
                        RvProvidersPhonebookAdapter)?.apply {
                    addAll(arrListProviders) // Add new data to the adapter
                }

                isLoading=false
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
        if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
            NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
        } else {
            // Reset pagination variables
            currentPage = 1
            totalPage = 1
            isLoading = false

            // Clear existing data
            arrListProviders.clear()

            if (paidSearchMode && lastRequestId.isNotEmpty()) searchNearby(lastRequestId)
            else allProvidersApiCall()
        }
        // Stop the refreshing animation
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {

        binding.rvProvidersPhonebook.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        binding.rvProvidersPhonebook.adapter = RvProvidersPhonebookAdapter(this@ProvidersPhoneBookActivity, mutableListOf(), this)
    }


    fun EditText.onSearch(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_SEARCH) {
                if (!NetworkUtils.isInternetAvailable(this@ProvidersPhoneBookActivity)) {
                    NetworkUtils.askToEnableInternet(this@ProvidersPhoneBookActivity)
                } else {
                    allProvidersApiCall()
                }
            }
            return@setOnEditorActionListener true
        }
    }

    override fun onProviderListBtnClick(providerId: String, providerPhone: String, arrPersonDetail: ArrayList<String>, from: Int) {
        if (from == 2) {
            openChat(arrPersonDetail)
            return
        }
        if (searchId.isEmpty() || providerPhone.contains("X")) {
            Toast.makeText(this, "Show nearby numbers to call this provider", Toast.LENGTH_SHORT).show()
            return
        }
        connectProvider(providerId, providerPhone, arrPersonDetail, from, false)
    }

    private fun connectProvider(
        providerId: String,
        providerPhone: String,
        arrPersonDetail: ArrayList<String>,
        from: Int,
        confirmHighUsage: Boolean
    ) {
        ProviderSearchApi.connect(this, token, ProviderConnectReq(searchId, providerId, confirmHighUsage)) { res ->
            val data = res?.data
            if (data?.warning == true) {
                AlertDialog.Builder(this)
                    .setMessage(data.message ?: res.message)
                    .setPositiveButton("Continue") { _, _ ->
                        connectProvider(providerId, providerPhone, arrPersonDetail, from, true)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                return@connect
            }
            if (data?.lowBalance == true) {
                Toast.makeText(this, res?.message ?: "Wallet balance is low", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, WalletActivity::class.java))
                return@connect
            }
            if (res == null || res.status_code != 1) {
                Toast.makeText(this, res?.message ?: "Could not connect", Toast.LENGTH_SHORT).show()
                return@connect
            }
            val mobile = if (data?.mobile.isNullOrBlank()) providerPhone else data?.mobile ?: providerPhone
            when (from) {
                0 -> openCallingScreen(mobile)
                1 -> openVoiceCall(arrPersonDetail)
                3 -> openWhatsApp(mobile)
            }
        }
    }

    override fun onProviderClick(providerDetails: ProviderDetails, min_price: Int) {
        if(categoryId.isNotEmpty()) {
            val newBundle = getNewBundle(providerDetails)

            Log.d("TAG489789", "min_price:$min_price")

            val intent = Intent(this@ProvidersPhoneBookActivity, ProviderDetailActivity::class.java)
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


    private fun openVoiceCall(arrPersonDetail: ArrayList<String>) {
        val intent= Intent(this, VoiceCallActivity::class.java)
        intent.putExtra("KeyPersonDetail",arrPersonDetail)
        startActivity(intent)
    }

    private fun openChat(arrPersonDetail: ArrayList<String>) {
        val intent= Intent(this, ChatActivity::class.java)
        intent.putExtra("KeyPersonDetail",arrPersonDetail)
        startActivity(intent)
    }

    private fun openCallingScreen(mobile:String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    // Permission is not granted, request it
                    ActivityCompat.requestPermissions(this as Activity, arrayOf(Manifest.permission.CALL_PHONE), REQUEST_CALL_PHONE_PERMISSION)
                } else {
                    // Permission is already granted, make the call
                    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$mobile"))
                    startActivity(intent)
                }
    }

    private fun openWhatsApp(providerPhone: String) {
        var number = "+91"+providerPhone
        try {
            number = number.replace(" ", "").replace("+", "")
            val sendIntent = Intent("android.intent.action.MAIN")
            sendIntent.setComponent(ComponentName("com.whatsapp", "com.whatsapp.Conversation"))
            sendIntent.putExtra("jid", PhoneNumberUtils.stripSeparators(number) + "@s.whatsapp.net")
            startActivity(sendIntent)
        } catch (e: Exception) {
            Log.e("MyTAG_WhatsApp", "ERROR_OPEN_MESSENGER$e")
        }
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

        dialogBinding.rvCategories.layoutManager = LinearLayoutManager(
            this,LinearLayoutManager.VERTICAL,false)

        dialogBinding.rvCategories.adapter = CategoriesSpecificListAdapter(
            this@ProvidersPhoneBookActivity, mutableListOf(),
            this,dialog,providerDetails,""+from)

        (dialogBinding.rvCategories.adapter as? CategoriesSpecificListAdapter)
            ?.apply {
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
//        else{
//            onOfferBidClick(providerDetails,min_price)
//        }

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


}