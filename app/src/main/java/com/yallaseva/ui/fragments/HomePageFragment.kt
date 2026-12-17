package com.yallaseva.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.yallaseva.R
import com.yallaseva.adapters.RvCategoriesListAdapter
import com.yallaseva.adapters.RvPopularServicesListAdapter
import com.yallaseva.databinding.FragmentHomePageBinding
import com.yallaseva.models_api.agora.gen_agora_token.req.GenAgoraTokenReq
import com.yallaseva.models_api.agora.gen_agora_token.res.GenAgoraTokenRes
import com.yallaseva.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.listing.all_category.res.CategoryDetails
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.ui.activities.BaseFragment
import com.yallaseva.ui.activities.CategoriesActivity
import com.yallaseva.ui.activities.ProvidersPhoneBookActivity
import com.yallaseva.utils.MyConstants.APP_KEY
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.RetrofitBuilder
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.ChatVoiceApiHelper
import com.yallaseva.view_models.api_helpers.HomeApiHelper
import io.agora.CallBack
import io.agora.chat.ChatClient
import io.agora.chat.ChatOptions
import retrofit2.Call
import retrofit2.Response

class HomePageFragment : BaseFragment(){
    lateinit var binding:FragmentHomePageBinding

    var arrListProviders=ArrayList<ProviderDetails>()
    lateinit var arrListCategories:ArrayList<CategoryDetails>
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var homeItemViewModel: HomeItemViewModel
//    lateinit var updateDeviceTokenViewModel: UpdateDeviceTokenViewModel
    var token=""
    var userId=""
    var myDeviceId=""

    val limitCategory=6

    private var currentIndex = 0
    private val arrSliderImages = intArrayOf(
        R.drawable.home_banner,
        R.drawable.service1_img,
        R.drawable.service2_img
    )


    private var agoraChatClient: ChatClient? = null
    private val appKey = APP_KEY
    companion object{
        var isAgoraJoined = false
    }
    private fun setupChatClient() {
        val options = ChatOptions()
        if (appKey.isEmpty()) {
            showLog("You need to set your AppKey")
            return
        }
        options.appKey = appKey // Set your app key in options
        agoraChatClient = ChatClient.getInstance()
        agoraChatClient?.init(requireContext(), options) // Initialize the ChatClient
        agoraChatClient?.setDebugMode(true) // Enable debug info output
    }

    private fun showLog(text: String) {
        Log.d("TAG1232424", text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=FragmentHomePageBinding.inflate(layoutInflater)
        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())

        token=sharedPreferencesHelper.getString("KeyToken","")
        userId=sharedPreferencesHelper.getString("KeyUserId","")

        myDeviceId = Settings.Secure.getString(requireActivity().contentResolver, Settings.Secure.ANDROID_ID)
        sharedPreferencesHelper.putString("KeyMyDeviceId",""+myDeviceId)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        homeItemViewModel=ViewModelProvider(this).get(HomeItemViewModel::class.java)
//        updateDeviceTokenViewModel=ViewModelProvider(this).get(UpdateDeviceTokenViewModel::class.java)



        binding.rvCategories.layoutManager = GridLayoutManager(context,3)
        binding.rvCategories.adapter = RvCategoriesListAdapter(requireContext(), mutableListOf())

        arrListCategories= ArrayList()

        RvCategoriesListAdapter.shimmerOn=true
        for(i in 1..limitCategory){
            arrListCategories.add(CategoryDetails("","",true,"",0,""))
        }

        (binding.rvCategories.adapter as? RvCategoriesListAdapter)?.apply {
            clearAll()
            addAll(arrListCategories)
        }

        binding.rvProviders.layoutManager = LinearLayoutManager(requireContext(),LinearLayoutManager.HORIZONTAL,false)
        binding.rvProviders.adapter = RvPopularServicesListAdapter(requireContext(), mutableListOf())

        arrListProviders= ArrayList()

        binding.apply {
            llSearchService.apply {
                setOnClickListener {
                    startActivity(Intent(requireContext(),CategoriesActivity::class.java))
                }
            }
            tvViewMoreCategories.apply {
                background=createRippleRadiusDrawable(context,this,null,10)
                setOnClickListener {
                    startActivity(Intent(requireContext(),CategoriesActivity::class.java))
                }
            }
            tvViewMoreProviders.apply {
                background=createRippleRadiusDrawable(context,this,null,10)
                setOnClickListener {
                    startActivity(Intent(requireContext(),ProvidersPhoneBookActivity::class.java))
                }
            }
        }

        setupChatClient() // Initialize the ChatClient

        refreshData()

        binding.swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }




        return binding.root
    }


    private fun refreshData(){
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            NetworkUtils.askToEnableInternet(requireContext())
        } else {
            homeItemApiCall()


            if(loginAndSetProfileStatus(sharedPreferencesHelper)==200){
                updateDeviceTokenApiCall()
//                agoraChatClient!!.logout(true, object : CallBack {
//                    override fun onSuccess() {
//                        showLog("Sign out success!")
//                    }
//
//                    override fun onError(code: Int, error: String) {
//                        showLog(error)
//                    }
//                })
                // if(!isAgoraJoined) {
                    genAgoraTokenApiCall()
                // }
            }
        }
        binding.swipeRefreshLayout.isRefreshing = false

    }


    private fun homeItemApiCall() {
        binding.shimmerLayout.startShimmer()

        HomeApiHelper.homeItemApiCall(requireContext(), ""){ homeItemRes->
            if(isAdded && context!=null && homeItemRes!=null){
                RvCategoriesListAdapter.shimmerOn=false

                val arrListBanner=homeItemRes?.data?.banner
                val arr= homeItemRes?.data?.category
                if (arr != null) {
                    Log.d("TAG646474343", "homeItemApiCall1: $arrListCategories")
                    arrListCategories=arr
                    if(arrListCategories.size>=6){
                        Log.d("TAG646474343", "homeItemApiCall2: $arrListCategories")
                        (binding.rvCategories.adapter as? RvCategoriesListAdapter)?.apply {
                            clearAll()
                            addAll(arrListCategories.subList(0,6))
                        }
                    }
                    else {
                        Log.d("TAG646474343", "homeItemApiCall3: $arrListCategories")
                        (binding.rvCategories.adapter as? RvCategoriesListAdapter)?.apply {
                            clearAll()
                            addAll(arrListCategories)
                        }
                    }
                }


                var arrListBannerImg=ArrayList<String>()
                if(arrListBanner != null) {
                    for (data in arrListBanner){
                        arrListBannerImg.add(data.image)
                    }
                }
                if(arrListBanner != null) {
                    if(arrListBanner.size!=0){
                        showBannerImageSlide(requireContext(),arrListBannerImg, binding.viewPager, binding.llDots,true)
                    }
                }

                binding.shimmerLayout.hideShimmer()
            }
            else{
                binding.shimmerLayout.hideShimmer()
            }
        }
    }

    fun updateDeviceTokenApiCall(){

        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if(it.isSuccessful){
                val fcmToken = it.result

                Log.d("TAG6637337", "fcmToken=$fcmToken")
                val updateDeviceTokenReq= UpdateDeviceTokenReq(""+myDeviceId,fcmToken)

                ChatVoiceApiHelper.updateDeviceTokenApiCall(requireContext(),""+token,updateDeviceTokenReq){

                }
//                updateDeviceTokenViewModel.updateDeviceTokenData(token,updateDeviceTokenReq)
            }
        }

    }

    private fun genAgoraTokenApiCall() {
        val apiService = RetrofitBuilder.apiService

        token=sharedPreferencesHelper.getString("KeyToken","")
        val userId=sharedPreferencesHelper.getString("KeyUserId","")
        val genAgoraTokenReq=GenAgoraTokenReq(""+userId)
        val call = apiService.postGenAgoraTokenApi(""+token,genAgoraTokenReq)

        call.enqueue(object : retrofit2.Callback<GenAgoraTokenRes> {
            override fun onResponse(
                call: Call<GenAgoraTokenRes>,
                response: Response<GenAgoraTokenRes>
            ) {

                if (response.isSuccessful) {
                    val genAgoraTokenRes = response.body()

                    val agoraToken=genAgoraTokenRes?.data!!
                    sharedPreferencesHelper.putString("KeyAgoraToken",agoraToken)


//                    val agoraToken =  TokenBuilder.getChatUserToken(requireContext(), userId)
//                    sharedPreferencesHelper.putString("KeyAgoraToken",agoraToken)
                    joinLeave(agoraToken)
                }
                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }

                }
            }

            override fun onFailure(
                call: Call<GenAgoraTokenRes>,
                t: Throwable
            ) {

                Log.d("TAG222", "onFailure GenAgoraTokenRes: $t")
                Toast.makeText(requireContext(), "Try Again! $t", Toast.LENGTH_SHORT).show()
            }
        })

    }

    fun joinLeave(agoraToken: String) {
        Log.d("TAGCheck", "joinLeave: From: $userId $agoraToken")
        if(agoraChatClient?.isLoggedInBefore == false) {

            agoraChatClient!!.loginWithAgoraToken(userId, agoraToken, object : CallBack {
                override fun onSuccess() {
                    showLog("Signed in")
                    Log.d("TAG8584994", "login success")
                    isAgoraJoined = true
//                    runOnUiThread { binding.tvIsActive.text = "Connected" }
                }

                override fun onError(code: Int, error: String) {
                    if(code == 200) { // Already joined
                        Log.d("TAG8584994", "onError1:$code $error $userId ${agoraToken}")
                        isAgoraJoined = true
//                        runOnUiThread { binding.tvIsActive.text = "Connected" }
                    } else {
                        Log.d("TAG8584994", "onError2:$code $error $userId ${agoraToken}")
                        showLog(error)
                    }
                }
            })
        }
    }

    

    



}