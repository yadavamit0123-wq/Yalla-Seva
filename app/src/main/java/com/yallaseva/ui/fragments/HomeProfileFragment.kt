package com.yallaseva.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.FragmentHomeProfileBinding
import com.yallaseva.databinding.LayoutCustomAlertDialogBinding
import com.yallaseva.ui.activities.BaseFragment
import com.yallaseva.ui.activities.ChatInboxActivity
import com.yallaseva.ui.activities.EditProfileActivity
import com.yallaseva.ui.activities.HomeActivity
import com.yallaseva.ui.activities.LoginActivity
import com.yallaseva.ui.activities.SearchHistoryActivity
import com.yallaseva.ui.activities.SetProfileActivity
import com.yallaseva.ui.activities.WalletActivity
import com.yallaseva.ui.activities.about_app.AboutUsActivity
import com.yallaseva.ui.activities.about_app.HelpSupportActivity
import com.yallaseva.ui.activities.about_app.PrivacyPolicyActivity
import com.yallaseva.ui.activities.about_app.TermsConditionsActivity
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.LoginApiHelper
import com.yallaseva.view_models.screen_my_profile.LogoutViewModel

class HomeProfileFragment : BaseFragment() {
    lateinit var binding: FragmentHomeProfileBinding
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var profileViewModel:ProfileViewModel
    lateinit var logoutViewModel: LogoutViewModel

    var profilePicUrl=""
    var gender=""
    var token=""

    override fun onResume() {
        super.onResume()
        if(loginAndSetProfileStatus(sharedPreferencesHelper)==200){
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                profileApiCall()
            }
        }


        binding.tvLogout.apply {
            if(loginAndSetProfileStatus(sharedPreferencesHelper)==200 || loginAndSetProfileStatus(sharedPreferencesHelper)==300){
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    text="Logout"
                }
            }
            else{
                text="Login"
            }

            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    if(text=="Logout"){
                        showLogoutAlertDialog()
                    }
                    else{

                        val loginIntent=Intent(context, LoginActivity::class.java)
                        startActivity(loginIntent)
                    }
                }

            }
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentHomeProfileBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())
//        profileViewModel=ViewModelProvider(this).get(ProfileViewModel::class.java)
        logoutViewModel=ViewModelProvider(this).get(LogoutViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

        binding.ivEditProfile.apply {
            background=createRippleDrawable(context,this,
                ContextCompat.getDrawable(context,R.drawable.profile_edit_ic))

            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    val intent =Intent(context,EditProfileActivity::class.java)
                    startActivity(intent)
                }

            }
        }

        binding.ivProfilePic.apply {
            setOnClickListener {
                showProfilePicDialog(requireContext(),this,profilePicUrl,gender)
            }
        }

        binding.apply {
            llWallet.setOnClickListener {
                if (loginAndSetProfileStatus(sharedPreferencesHelper) == 200) {
                    startActivity(Intent(requireContext(), WalletActivity::class.java))
                } else {
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                }
            }
            llSearchHistory.setOnClickListener {
                if (loginAndSetProfileStatus(sharedPreferencesHelper) == 200) {
                    startActivity(Intent(requireContext(), SearchHistoryActivity::class.java))
                } else {
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                }
            }
            llMyChats.setOnClickListener {
                startActivity(Intent(requireContext(),ChatInboxActivity::class.java))
            }
            llAboutUs.setOnClickListener {
                startActivity(Intent(requireContext(), AboutUsActivity::class.java))
            }
            llHelpSupport.setOnClickListener {
                startActivity(Intent(requireContext(), HelpSupportActivity::class.java))
            }
            llTermsCondition.setOnClickListener {
                startActivity(Intent(requireContext(), TermsConditionsActivity::class.java))
            }
            llPrivacyPolicy.setOnClickListener {
                startActivity(Intent(requireContext(), PrivacyPolicyActivity::class.java))
            }
        }


        val loginIntent=Intent(context, LoginActivity::class.java)
        val setProfileIntent=Intent(context, SetProfileActivity::class.java)



        binding.tvLogout.apply {
            if(loginAndSetProfileStatus(sharedPreferencesHelper)==200 || loginAndSetProfileStatus(sharedPreferencesHelper)==300){
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    text="Logout"
                }
            }
            else{
                text="Login"
            }

            setOnClickListener {
                if (!NetworkUtils.isInternetAvailable(requireContext())) {
                    NetworkUtils.askToEnableInternet(requireContext())
                } else {
                    if(text=="Logout"){
                        showLogoutAlertDialog()
                    }
                    else{
                        startActivity(loginIntent)
                    }
                }

            }
        }

        if(loginAndSetProfileStatus(sharedPreferencesHelper)==200){
            if (!NetworkUtils.isInternetAvailable(requireContext())) {
                NetworkUtils.askToEnableInternet(requireContext())
            } else {
                profileApiCall()
            }
        }
        else if(loginAndSetProfileStatus(sharedPreferencesHelper)==300){
            binding.apply {
                ivEditProfile.setOnClickListener {
                    startActivity(setProfileIntent)
                }
                llMyChats.setOnClickListener {
                    startActivity(setProfileIntent)
                }

                llHelpSupport.setOnClickListener {
                    startActivity(setProfileIntent)
                }
            }
        }
        else{
            binding.apply {
                llMyChats.setOnClickListener {
                    startActivity(loginIntent)
                }
                ivEditProfile.setOnClickListener {
                    startActivity(loginIntent)
                }

                llHelpSupport.setOnClickListener {
                    startActivity(loginIntent)
                }
            }
        }


        return binding.root
    }




    private fun profileApiCall() {
        token=sharedPreferencesHelper.getString("KeyToken","")

        LoginApiHelper.profileApiCall(requireContext(),""+token){ profileRes->
            if(isAdded && context!=null && profileRes!=null){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {
                    gender=profileData.gender.trim()
                    profilePicUrl=profileData.userImg
                    Glide.with(requireContext())
                        .load(profilePicUrl)
//                    .thumbnail(Glide.with(requireContext()).load(R.drawable.loading_gif))
                        .placeholder(R.drawable.loading_gif)
                        .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                        .into(binding.ivProfilePic)

                }

            }
            else{

            }
        }

    }

    private fun showLogoutAlertDialog() {
        val builder = AlertDialog.Builder(requireContext())
        //builder.setTitle("Alert!")

            R.layout.layout_custom_alert_dialog
        val alertDialogBinding= LayoutCustomAlertDialogBinding
            .inflate(layoutInflater)
        builder.setView(alertDialogBinding.root)

        alertDialogBinding.tvAlert.text="Alert!"
        alertDialogBinding.tvMessage.text="Do you want to logout?"
        alertDialogBinding.tvPositiveBtn.setTextColor(Color.RED)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        alertDialogBinding.tvPositiveBtn.setOnClickListener {

            logOutApiCall()
            sendDialogDataToActivity("Yes")
            dialog.dismiss()
        }
        alertDialogBinding.tvNegativeBtn.setOnClickListener {
            sendDialogDataToActivity("No")
            dialog.dismiss()
        }


    }

    private fun sendDialogDataToActivity(data: String) {
        Log.d("TAG", "receivedAlertData: $data")
    }

    private fun logOutApiCall(){

        logoutViewModel.logoutLiveData.observe(viewLifecycleOwner, Observer {logoutRes->
            Log.d("MyTAG", "logOutApiCall: ${logoutRes?.message}")


        })

        logoutViewModel.errorLiveData.observe(viewLifecycleOwner, Observer{errorMessage->
            Log.d("MyTAG", "logoutApiCallError: $errorMessage")

            Toast.makeText(requireContext(), ""+errorMessage, Toast.LENGTH_SHORT).show()
        })

        logoutViewModel.logoutData(""+token)

        sharedPreferencesHelper.putString("KeyIsProfileSetupDone","false")
        sharedPreferencesHelper.putString("KeyIsAlreadyLoggedIn","false")
        sharedPreferencesHelper.putString("KeyToken","")
        //sharedPreferencesHelper.clearAll()

        Toast.makeText(requireContext(), "Logged Out Successfully.", Toast.LENGTH_SHORT).show()
        val intent= Intent(requireContext(),HomeActivity::class.java)
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)

    }




}