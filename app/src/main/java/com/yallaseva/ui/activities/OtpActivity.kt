package com.yallaseva.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.yallaseva.R
import com.yallaseva.databinding.ActivityOtpBinding
import com.yallaseva.models_api.auth.login.req.LoginReq
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.api_helpers.LoginApiHelper

class OtpActivity : BaseActivity() {
    lateinit var binding: ActivityOtpBinding

    lateinit var otp:String
    private var isTimerRunning = false

//    lateinit var getCredentialsViewModel: GetCredentialsViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
//    lateinit var otpViewModel: OtpViewModel
//    lateinit var loginViewModel: LoginViewModel

    companion object{
        var myToken:String? =null
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        // Initialize ViewModel
//        getCredentialsViewModel=ViewModelProvider(this).get(GetCredentialsViewModel::class.java)
//        otpViewModel = ViewModelProvider(this).get(OtpViewModel::class.java)
//        loginViewModel = ViewModelProvider(this).get(LoginViewModel::class.java)

        binding.tvPhoneNumber.text=sharedPreferencesHelper.getString("KeyFormattedPhoneNumber","+00 00000 00000")

//        binding.etOtp1.requestFocus()
//        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@OtpActivity,this,ContextCompat.getDrawable(
                this@OtpActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }

        binding.btnContinue.setOnClickListener {

            if (binding.etOtp1.text.toString()==""||binding.etOtp2.text.toString()==""||
                binding.etOtp3.text.toString() ==""||binding.etOtp4.text.toString()==""||
                binding.etOtp5.text.toString()==""||binding.etOtp6.text.toString()=="")
            {

                Toast.makeText(this, "Otp is required!", Toast.LENGTH_SHORT).show()
            }
            else{
                if (!NetworkUtils.isInternetAvailable(this)) {
                    NetworkUtils.askToEnableInternet(this)
                } else {
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Verifying...",0)
                    binding.btnContinue.text = ""
                    otp=(binding.etOtp1.text.toString()+binding.etOtp2.text.toString()
                            +binding.etOtp3.text.toString()
                            +binding.etOtp4.text.toString()+binding.etOtp5.text.toString()
                            +binding.etOtp6.text.toString())

                    otpApiCall(otp)
                }

            }
        }

        resetTimer()
        binding.tvResendOTP.setOnClickListener {

            if (!isTimerRunning) {
                binding.btnContinue.text=""
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Sending...",0)

                resetTimer()
                if (!NetworkUtils.isInternetAvailable(this)) {
                    NetworkUtils.askToEnableInternet(this)
                } else {
                    resendOtpApiCall()
                }
            }
        }

        val editTexts = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4, binding.etOtp5, binding.etOtp6)
        for (i in editTexts.indices) {
            val currentEditText = editTexts[i]
            val nextEditText = if (i < editTexts.lastIndex) editTexts[i + 1] else null
            val previousEditText = if (i > 0) editTexts[i - 1] else null

            // Add TextWatcher
            currentEditText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(editable: Editable) {
                    if (editable.length == 1 && nextEditText != null) {
                        nextEditText.requestFocus()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            // Add OnKeyListener
            currentEditText.setOnKeyListener { v, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentEditText.text.isEmpty() && previousEditText != null) {
                    previousEditText.text = null
                    previousEditText.requestFocus()
                    true
                } else {
                    false
                }
            }
        }

        binding.etOtp6.onImeAction{}

    }


    fun EditText.onImeAction(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_DONE) {
                binding.btnContinue.performClick()
            }
            return@setOnEditorActionListener true
        }
    }

    /*private fun resendOtpApiCall() {
        var isNewOtpSent=false

        loginViewModel.loginLiveData.observe(this, Observer { loginRes ->

            if (!isNewOtpSent) {

                Log.d("MyTAG", "" + loginRes?.message)

                sharedPreferencesHelper.putString("KeyToken", "" + loginRes?.data?.token)

                binding.btnContinue.text="Continue"
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                Toast.makeText(this, "New OTP sent on given mobile.", Toast.LENGTH_SHORT).show()


                isNewOtpSent = true

            }

        })

        loginViewModel.errorLiveData.observe(this, Observer { errorMessage ->

            binding.btnContinue.text="Continue"
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)

            Toast.makeText(this@OtpActivity, errorMessage, Toast.LENGTH_SHORT).show()
            Log.d("MyTAG", "Error: "+errorMessage)
        })

        val phoneNumber=sharedPreferencesHelper.getString("KeyPhoneNumber","")
        val loginReq= LoginReq("91"
            ,phoneNumber
            , LoginActivity.userType
        )
        loginViewModel.loginData(loginReq)

    }*/

    private fun resetTimer() {
        binding.tvResendOTP.isClickable = false
        binding.tvResendOTP.visibility=View.INVISIBLE
        isTimerRunning = true

        object : CountDownTimer(30100, 1000) {
            // Callback function, fired on regular interval
            override fun onTick(millisUntilFinished: Long) {
                binding.tvCountDownTime.text = "00:" + "%02d".format(millisUntilFinished / 1000)
            }

            // Callback function, fired when the time is up
            override fun onFinish() {
                binding.tvCountDownTime.text = "00:00"
                binding.tvResendOTP.isClickable = true
                binding.tvResendOTP.visibility=View.VISIBLE
                isTimerRunning = false
            }
        }.start()

    }

    /*private fun otpApiCall(otp: String) {
        otpViewModel.otpLiveData.observe(this, Observer { otpRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+otpRes?.message)

            // Do something with the modelRes data
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"

            sharedPreferencesHelper.putString("KeyIsAlreadyLoggedIn","true")
            sharedPreferencesHelper.putString("KeyToken",""+otpRes?.data?.token)
            sharedPreferencesHelper.putString("KeyUserId",""+otpRes?.data?.User?._id)
            myToken=otpRes?.data?.token

            getCredentialsApiCall(""+otpRes?.data?.token)

            val profileCompletedCode= otpRes?.data?.User?.profile_completed
            Toast.makeText(this, "OTP verification successful.", Toast.LENGTH_SHORT).show()
            if(profileCompletedCode==0){
                val intent= Intent(this,SetProfileActivity::class.java)
                startActivity(intent)
                finish()
            }
            else{
                sharedPreferencesHelper.putString("KeyIsProfileSetupDone","true")
                val intent= Intent(this,HomeActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
        })

        otpViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Toast.makeText(this@OtpActivity, errorMessage, Toast.LENGTH_SHORT).show()
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnContinue.text="Continue"
        })

        // Trigger API call
        val token=sharedPreferencesHelper.getString("KeyToken","")
        val phoneNumber=sharedPreferencesHelper.getString("KeyPhoneNumber","")
        otpViewModel.otpData(""+token,"91","$otp",""+phoneNumber)


    }*/


    /*private fun getCredentialsApiCall(token: String) {

        getCredentialsViewModel.getCredentialsLiveData.observe(this,Observer{getCredentialsRes->
            Log.d("MyTAG", "getCredentialsApiCall: ${getCredentialsRes?.message}")

            if(getCredentialsRes != null) {
                getCredentialsRes.data.apply {
                    val access_key=keyId
                    val bucket_name=bucketName
                    val region=region
                    val screte_access_key= accessKey

                    sharedPreferencesHelper.putString("cred_access_key",access_key)
                    sharedPreferencesHelper.putString("cred_bucket_name",bucket_name)
                    sharedPreferencesHelper.putString("cred_region",region)
                    sharedPreferencesHelper.putString("cred_screte_access_key",screte_access_key)
                }
            }


        })
        getCredentialsViewModel.errorLiveData.observe(this,Observer{errorMessage->
            Log.d("MyTAG", "getCredentialsApiCall: $errorMessage")


            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()
        })


        getCredentialsViewModel.getCredentialsData(token)
    }
*/


    private fun otpApiCall(otp: String) {
        val token=sharedPreferencesHelper.getString("KeyToken","")
        val phoneNumber=sharedPreferencesHelper.getString("KeyPhoneNumber","")

        LoginApiHelper.otpApiCall(this,""+token,"91","$otp",""+phoneNumber){ otpRes ->
            if(otpRes!=null) {

                Log.d("MyTAG", "" + otpRes?.message)

                // Do something with the modelRes data
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text="Continue"

                sharedPreferencesHelper.putString("KeyIsAlreadyLoggedIn","true")
                sharedPreferencesHelper.putString("KeyToken",""+otpRes?.data?.token)
                sharedPreferencesHelper.putString("KeyUserId",""+otpRes?.data?.User?._id)
                myToken=otpRes?.data?.token

                getCredentialsApiCall(""+otpRes?.data?.token)

                val profileCompletedCode= otpRes?.data?.User?.profile_completed
                Toast.makeText(this, "OTP verification successful.", Toast.LENGTH_SHORT).show()
                if(profileCompletedCode==0){
                    val intent= Intent(this,SetProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                else{
                    sharedPreferencesHelper.putString("KeyIsProfileSetupDone","true")
                    val intent= Intent(this,HomeActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }

            }
            else{
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text="Continue"
            }
        }
    }

    private fun resendOtpApiCall() {

        val phoneNumber=sharedPreferencesHelper.getString("KeyPhoneNumber","")
        val loginReq= LoginReq("91"
            ,phoneNumber
            , LoginActivity.userType
        )
        LoginApiHelper.loginApiCall(this,loginReq){ loginRes ->
            if(loginRes!=null){

                loginRes.data.apply {
                    sharedPreferencesHelper.putString("KeyToken",""+token)

                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                    binding.btnContinue.text="Continue"

                    Toast.makeText(this@OtpActivity, "New OTP sent on given mobile.", Toast.LENGTH_SHORT).show()

                }
            }
            else{

                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text="Continue"
            }
        }
    }

    private fun getCredentialsApiCall(token: String) {

        LoginApiHelper.getCredentialsApiCall(this,token){ getCredentialsRes ->
            if(getCredentialsRes!=null){
                getCredentialsRes.data.apply {
                    val access_key=keyId
                    val bucket_name=bucketName
                    val region=region
                    val screte_access_key= accessKey

                    sharedPreferencesHelper.putString("cred_access_key",access_key)
                    sharedPreferencesHelper.putString("cred_bucket_name",bucket_name)
                    sharedPreferencesHelper.putString("cred_region",region)
                    sharedPreferencesHelper.putString("cred_screte_access_key",screte_access_key)
                }
            }
            else{

            }
        }
    }

}