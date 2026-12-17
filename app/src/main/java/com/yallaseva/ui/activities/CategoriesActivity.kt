package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.yallaseva.R
import com.yallaseva.adapters.RvCategoriesListAdapter
import com.yallaseva.databinding.ActivityCategoriesBinding
import com.yallaseva.models_api.error.res.ErrorRes
import com.yallaseva.models_api.listing.all_category.res.AllCategoryRes
import com.yallaseva.utils.RetrofitBuilder
import com.yallaseva.utils.SharedPreferencesHelper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoriesActivity : BaseActivity()  {
    lateinit var binding: ActivityCategoriesBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper



    private var isLoading = false
    private var currentPage = 1
    private var totalPage = 1
    private var limit = 12
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityCategoriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)


        setupRecyclerView()




        binding.swipeRefreshLayout.setOnRefreshListener {
            // Handle the refresh action
            refreshData()
        }

        binding.rvCategories.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // End of list reached, load more data
                    if (!isLoading && currentPage < totalPage) {
                        isLoading = true
                        currentPage++
                        binding.pbLoaderBottom.visibility = View.VISIBLE
                        loadMoreData()
                    }
                }
            }
        })


        allCategoryApiCall()


        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@CategoriesActivity,this, ContextCompat.getDrawable(
                this@CategoriesActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.ivNotificationBtn.apply {
            background=createRippleDrawable(this@CategoriesActivity,this,ContextCompat.getDrawable(
                this@CategoriesActivity,R.drawable.home_notification_ic
            ))
            setOnClickListener {
                when(loginAndSetProfileStatus(sharedPreferencesHelper)){
                    200->startActivity(Intent(this@CategoriesActivity,NotificationActivity::class.java))
                    300->startActivity(Intent(this@CategoriesActivity,SetProfileActivity::class.java))
                    400->startActivity(Intent(this@CategoriesActivity,LoginActivity::class.java))
                }
            }
        }


        binding.ivSearchIcon.setOnClickListener {
            allCategoryApiCall()
        }
        binding.etSearchService.doOnTextChanged { text, start, before, count ->
            allCategoryApiCall()
        }

        binding.etSearchService.onSearch{}

    }

    private fun loadMoreData() {
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllCategoryApi(""+currentPage,""+limit,""+binding.etSearchService.text.toString(), true)

        call.enqueue(object : retrofit2.Callback<AllCategoryRes> {
            override fun onResponse(
                call: Call<AllCategoryRes>,
                response: Response<AllCategoryRes>
            ) {
                isLoading = false
                binding.pbLoaderBottom.visibility = View.INVISIBLE

                if (response.isSuccessful) {
                    val allCategoryRes = response.body()

                    val arrListCategories = allCategoryRes?.data?.Category

                    // Append new data to the adapter
                    (binding.rvCategories.adapter as? RvCategoriesListAdapter)?.addAll(arrListCategories)

                    Log.d("TAG12121", "\nloadCall:$arrListCategories")
                }
                else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(this@CategoriesActivity, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(this@CategoriesActivity, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                    binding.pbLoaderBottom.visibility = View.INVISIBLE
                }
            }

            override fun onFailure(
                call: Call<AllCategoryRes>,
                t: Throwable
            ) {
                isLoading = false
                binding.pbLoaderBottom.visibility = View.INVISIBLE
                Log.d("TAG222", "onFailure AllCategoryRes: $t")
                Toast.makeText(this@CategoriesActivity, "Try Again! $t", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun allCategoryApiCall(){
        currentPage=1
        binding.lpbLoader.visibility=View.VISIBLE
        val apiService = RetrofitBuilder.apiService
        val call = apiService.getAllCategoryApi(""+currentPage,""+limit,""+binding.etSearchService.text.toString(), true)

        call.enqueue(object : Callback<AllCategoryRes> {
            override fun onResponse(
                call: Call<AllCategoryRes>,
                response: Response<AllCategoryRes>
            ) {
                if (response.isSuccessful) {

                    val allCategoryRes = response.body()

                    val arrListCategories = allCategoryRes?.data?.Category

                    if(arrListCategories?.isEmpty() == true){
                        binding.tvNoData.visibility=View.VISIBLE
                    }
                    else{
                        binding.tvNoData.visibility=View.GONE
                    }

                    // Append new data to the adapter
                    (binding.rvCategories.adapter as? RvCategoriesListAdapter)?.apply {
                        clearAll()
                        addAll(arrListCategories)
                    }

                    val totalCount=(allCategoryRes?.data?.total_Category ?: 1)
                    totalPage = (Math.ceil(totalCount.toDouble() / limit)).toInt()

                    binding.lpbLoader.visibility=View.INVISIBLE

                    Log.d("TAG12121", "\napiCall:$arrListCategories")
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorRes::class.java)
                        val errorMessage = errorResponse.message
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(this@CategoriesActivity, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        val errorMessage = response.message()
                        Log.d("MyTAG", "ApiCall: $errorMessage")
                        Toast.makeText(this@CategoriesActivity, ""+errorMessage, Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                    binding.pbLoaderBottom.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<AllCategoryRes>, t: Throwable) {
                Log.d("TAG222", "onFailure AllCategoryRes: $t")
                Toast.makeText(this@CategoriesActivity, "Try Again! $t", Toast.LENGTH_SHORT).show()
                binding.lpbLoader.visibility=View.INVISIBLE
            }
        })
    }



    private fun refreshData() {
        // Reset pagination variables
        currentPage = 1
        totalPage = 1
        isLoading = false

        // Make API call to fetch updated data
        allCategoryApiCall()

        // Stop the refreshing animation
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun setupRecyclerView() {

        binding.rvCategories.layoutManager = GridLayoutManager(this,3)

        binding.rvCategories.adapter = RvCategoriesListAdapter(this@CategoriesActivity, mutableListOf())
    }


    fun EditText.onSearch(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_SEARCH) {
                Log.d("TAG56326523",textView.text.toString())
                allCategoryApiCall()
            }
            return@setOnEditorActionListener true
        }
    }

    

    
}