package com.yallaseva.ui.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.yallaseva.R
import com.yallaseva.databinding.ActivityLoginBinding
import com.yallaseva.models_api.auth.login.req.LoginReq
import com.yallaseva.models_api.auth.social_login.google.req.GoogleLoginReq
import com.yallaseva.ui.activities.about_app.PrivacyPolicyActivity
import com.yallaseva.ui.activities.about_app.TermsConditionsActivity
import com.yallaseva.utils.NetworkUtils
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.LoginGoogleViewModel
import com.yallaseva.view_models.api_helpers.LoginApiHelper

class LoginActivity : BaseActivity() {
    lateinit var binding: ActivityLoginBinding
    private var isOtpActivityLaunched = false
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    private val PERMISSION_REQ_ID_RECORD_AUDIO = 22
    private val PERMISSION_REQ_ID_CAMERA = PERMISSION_REQ_ID_RECORD_AUDIO + 1

//    lateinit var loginViewModel: LoginViewModel
    lateinit var loginGoogleViewModel: LoginGoogleViewModel
//    lateinit var profileViewModel: ProfileViewModel
//    lateinit var getCredentialsViewModel: GetCredentialsViewModel

    private val RC_SIGN_IN = 123 // Request code for Google Sign-In

    companion object {
        const val userType = 1

    }

    override fun onResume() {
        super.onResume()

        isOtpActivityLaunched = false
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreenOnly()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)

        val myDeviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        sharedPreferencesHelper.putString("KeyMyDeviceId",""+myDeviceId)

        val isLocationSaved=sharedPreferencesHelper.getBoolean("KeyIsLocationSaved",true)
        if(!isLocationSaved){
            Log.d("MyTAG","Location not saved.")
            getLocation()
        }
        else{
            Log.d("MyTAG","Location already saved.")
        }

        // Initialize ViewModel
//        loginViewModel = ViewModelProvider(this).get(LoginViewModel::class.java)
        loginGoogleViewModel = ViewModelProvider(this).get(LoginGoogleViewModel::class.java)
//        profileViewModel = ViewModelProvider(this).get(ProfileViewModel::class.java)
//        getCredentialsViewModel = ViewModelProvider(this).get(GetCredentialsViewModel::class.java)


        initGoogleSignIn()



        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.ivGoogleLogin.background=createRippleDrawable(this,binding.ivGoogleLogin,
            ContextCompat.getDrawable(this,R.drawable.login_google))




        binding.btnContinue.setOnClickListener {
            if(binding.etPhoneNumber.text.toString().isEmpty()){
                Toast.makeText(this, "Phone number is required!", Toast.LENGTH_SHORT).show()
            }
            else if(binding.etPhoneNumber.text.toString().trim().length<10){
                Toast.makeText(this, "Invalid phone number!", Toast.LENGTH_SHORT).show()
            }
            else if (!binding.cbTerms.isChecked)
            {
                Toast.makeText(this, "Please accept Terms and Conditions to continue!", Toast.LENGTH_SHORT).show()
            }
            else{
                if (!NetworkUtils.isInternetAvailable(this)) {
                    NetworkUtils.askToEnableInternet(this)
                } else {
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Verifying...",0)
                    binding.btnContinue.text = ""
                    loginApiCall()
                }


            }
        }

        val str = binding.tvTerms.text
        val ss = SpannableString(str)
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@LoginActivity, TermsConditionsActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(this@LoginActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }

        val clickableSpan2: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@LoginActivity, PrivacyPolicyActivity::class.java)
                startActivity(intent)
                // Toggle highlight state
                isHighlighted = !isHighlighted
                // Force redraw to apply or remove highlight
                textView.invalidate()
                // Remove highlight after 0.5 second
                Handler().postDelayed({
                    isHighlighted = false // Reset highlight state after 1 second
                    textView.invalidate() // Force redraw to remove highlight
                }, 500) // 500 milliseconds = 0.5 second
            }
            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                if (isHighlighted) {
                    ds.bgColor = ContextCompat.getColor(this@LoginActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }
        ss.setSpan(clickableSpan, 15, 27, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        ss.setSpan(clickableSpan2, 30, 44, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        binding.tvTerms.text = ss
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = ContextCompat.getColor(this,R.color.color_dark_highlight)


        binding.etPhoneNumber.onImeAction{}

        checkSelfPermission(Manifest.permission.RECORD_AUDIO, PERMISSION_REQ_ID_RECORD_AUDIO)

    }

    private fun checkSelfPermission(permission: String, requestCode: Int): Boolean {
        if (ContextCompat.checkSelfPermission(this, permission) !=
            PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(permission),
                requestCode)
            return false
        }
        return true
    }

    fun EditText.onImeAction(onSearch : () -> Unit){
        this.setOnEditorActionListener { textView, actionID, keyEvent ->

            if(actionID == EditorInfo.IME_ACTION_DONE) {
                Log.d("TAG56326523",textView.text.toString())
                binding.btnContinue.performClick()
            }
            return@setOnEditorActionListener true
        }
    }



    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val phoneNumberUtil = PhoneNumberUtil.getInstance()
        try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, null)
            return phoneNumberUtil.isValidNumber(parsedNumber)
        } catch (e: NumberParseException) {
            return false
        }
    }
    private fun saveMyLoginData() {
        sharedPreferencesHelper.putString("KeyFormattedPhoneNumber",binding.tvCountryCode.formattedFullNumber)
        sharedPreferencesHelper.putString("KeyUnformattedPhoneNumber",binding.tvCountryCode.fullNumberWithPlus)
        sharedPreferencesHelper.putString("KeyPhoneNumber",binding.etPhoneNumber.text.toString())
    }

    private fun loginApiCall() {
        val loginReq= LoginReq(binding.tvCountryCode.selectedCountryCode
            ,binding.etPhoneNumber.text.toString()
            ,userType)

        LoginApiHelper.loginApiCall(this,loginReq){ loginRes ->
            if(loginRes!=null){

                loginRes.data.apply {
                    Log.d("MyTAG", ""+loginRes?.message)

                    sharedPreferencesHelper.putString("KeyToken",""+loginRes?.data?.token)
                    saveMyLoginData()
                    showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                    binding.btnContinue.text="Continue"

                    val intent=Intent(this@LoginActivity,OtpActivity::class.java)
                    startActivity(intent)

                }
            }
            else{

                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text="Continue"
            }
        }

    }

    private fun initGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.google_web_client_id))
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Trigger Google Sign-In when a button is clicked or as needed
        binding.ivGoogleLogin.setOnClickListener {
            if (!NetworkUtils.isInternetAvailable(this)) {
                NetworkUtils.askToEnableInternet(this)
            } else {
                val signInIntent = googleSignInClient.signInIntent
                startActivityForResult(signInIntent, RC_SIGN_IN)
            }

        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
        }
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)

            // Get user details from the GoogleSignInAccount
            Log.d("TAG4454", "handleSignInResult: $account")
            Log.d("TAG4454", "handleSignInResult: ${account.id}")
            Log.d("TAG4454", "handleSignInResult: ${account.idToken}")
            val email = account?.email ?: ""
            val socialId = account?.id ?: ""
            val displayName = account.displayName ?: ""
            val photoUrl = "${account.photoUrl}" ?: ""
            val userType = 1 // Assuming userType 1 for Google Sign-In

            Log.d("TAG748584", "handleSignInResult: ${account.displayName}")
            Log.d("TAG748584", "handleSignInResult: ${account.photoUrl}")
            // Call the API method for social login
            performGoogleLogin(email, socialId, userType,displayName,photoUrl)
        } catch (e: ApiException) {

            // Handle Google Sign-In failure
            Log.w("GoogleSignIn", "signInResult:failed code=" + e.statusCode)
            Log.w("GoogleSignIn", "signInResult:failed code=" + e.message)
        }
    }

    private fun performGoogleLogin(
        email: String,
        socialId: String,
        userType: Int,
        displayName: String,
        photoUrl: String
    ) {
        binding.clLoader.visibility=View.VISIBLE

        Log.d("MyTAG", "performGoogleLogin: $email, $socialId, $userType")

        loginGoogleViewModel.loginGoogleLiveData.observe(this, Observer { googleLoginRes ->
            // Handle successful response in activity
            Log.d("MyTAG", ""+googleLoginRes?.message)

            val profileData=googleLoginRes?.data
            val token=profileData?.token.toString()
            sharedPreferencesHelper.putString("KeyToken",""+token)

            sharedPreferencesHelper.putString("KeyIsAlreadyLoggedIn","true")
            sharedPreferencesHelper.putString("KeyUserId",""+profileData?.userId)

            getCredentialsApiCall(token)

            val profileCompletedCode= profileData?.profile_completed
            Toast.makeText(this, "Login successful.", Toast.LENGTH_SHORT).show()
            if(profileCompletedCode==0){
                val intent= Intent(this,SetProfileActivity::class.java)
                intent.putExtra("KeyFromSocialLogin",true)
                intent.putExtra("KeySocialEmail",""+email)
                intent.putExtra("KeySocialName",""+displayName)
                intent.putExtra("KeySocialPhoto",""+photoUrl)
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



            binding.clLoader.visibility=View.GONE



            //profileApiCall(""+googleLoginRes?.data,displayName,photoUrl)


        })

        loginGoogleViewModel.errorLiveData.observe(this, Observer { errorMessage ->
            // Handle error response in activity
            Log.d("MyTAG", "Error: "+errorMessage)
//            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
//            binding.btnContinue.text="Continue"
            Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_SHORT).show()
            binding.clLoader.visibility=View.GONE
        })

        // Trigger API call
        val loginGoogleReq=GoogleLoginReq(""+email,""+socialId,userType)
        loginGoogleViewModel.loginGoogleData(loginGoogleReq)

    }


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
    }*/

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