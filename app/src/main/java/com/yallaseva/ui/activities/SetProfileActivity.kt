package com.yallaseva.ui.activities

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.livedoctorapp_aadityaappsinvo.utils.convertContentFilePath_To_FilePath
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.yallaseva.R
import com.yallaseva.adapters.AddressesListAdapter
import com.yallaseva.databinding.ActivitySetProfileBinding
import com.yallaseva.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallaseva.models_api.auth.pincode.res.Address
import com.yallaseva.models_api.auth.set_profile.req.SetProfileReq
import com.yallaseva.ui.activities.about_app.PrivacyPolicyActivity
import com.yallaseva.ui.activities.about_app.TermsConditionsActivity
import com.yallaseva.utils.AmazonS3Uploader
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.SetProfileViewModel
import com.yallaseva.view_models.api_helpers.LoginApiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class SetProfileActivity : BaseActivity(), AddressesListAdapter.OnAddressClickListener {
    lateinit var binding: ActivitySetProfileBinding
    private var selectedFromDate: Calendar = Calendar.getInstance()
    var gender="male"
    lateinit var token:String
    var lat=0.0
    var long=0.0
    var cityName=""

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var setProfileViewModel: SetProfileViewModel

    var uploadedPicUrl=""
    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySetProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        setProfileViewModel=ViewModelProvider(this).get(SetProfileViewModel::class.java)

        token=sharedPreferencesHelper.getString("KeyToken","")

//        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
//        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()
//        cityName=sharedPreferencesHelper.getString("KeyCurrentCity","").toString()

        setupRecyclerView()


        val flag=intent.getBooleanExtra("KeyFromSocialLogin",false)


        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.tvCountryCode.fullNumber=sharedPreferencesHelper.getString("KeyUnformattedPhoneNumber","")

        if(flag){
            binding.etPhoneNumber.apply {
                isClickable=true
                isFocusable = true
                isFocusableInTouchMode=true
                isCursorVisible=true
                setText("")
            }
            binding.etEmail.apply {
                val email=intent.getStringExtra("KeySocialEmail")
                val socialName=intent.getStringExtra("KeySocialName")
                val photoUrl=intent.getStringExtra("KeySocialPhoto")
                uploadedPicUrl=photoUrl.toString()
                Glide.with(this)
                    .load(photoUrl)
                    .into(binding.ivProfilePic)
                val arrName=socialName?.split(" ")
                binding.etFirstName.setText(""+arrName?.get(0))
                binding.etLastName.setText(""+arrName?.get(arrName.size-1))
                setText(email)
                isClickable=false
                isFocusable = false
            }
        }
        else{
            binding.etPhoneNumber.apply {
                isClickable=false
                isFocusable = false
            }
        }

        binding.etPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if(hasFocus){
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_focused_bg)
            }
            else{
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_unfocused_bg)
            }
        }

        val genderMaleSelector=genderDrawable(
            ContextCompat.getDrawable(this,R.drawable.set_profile_male_selected)!!
            , ContextCompat.getDrawable(this,R.drawable.set_profile_male_unselected)!!)

        val genderFemaleSelector=genderDrawable(
            ContextCompat.getDrawable(this,R.drawable.set_profile_female_selected)!!
            , ContextCompat.getDrawable(this,R.drawable.set_profile_female_unselected)!!)

        val genderOtherSelector=genderDrawable(
            ContextCompat.getDrawable(this,R.drawable.set_profile_other_selected)!!
            , ContextCompat.getDrawable(this,R.drawable.set_profile_other_unselected)!!)

        binding.cbGenderMale.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderMaleSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="male"
                selectedGenderIs(this)
            }
        }
        binding.cbGenderFemale.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderFemaleSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="female"
                selectedGenderIs(this)
            }
        }
        binding.cbGenderOther.apply {
            setCompoundDrawablesWithIntrinsicBounds(genderOtherSelector, null, null, null)
            setOnClickListener {
                isChecked=true
                gender="other"
                selectedGenderIs(this)
            }
        }


        binding.etDOB.setOnClickListener {
            // Set blue background
            binding.etDOB.setBackgroundResource(R.drawable.et_focused_bg)

            // Calculate 18 years ago from the current date
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.YEAR, -18)
            val eighteenYearsAgo = calendar.timeInMillis

            val datepickerdialog = DatePickerDialog(
                this, { _, year, monthOfYear, dayOfMonth ->
                    // Display Selected date in tvFromDate
                    val selectedDate =
                        String.format("%02d/%02d/%04d", dayOfMonth, monthOfYear + 1, year)
                    binding.etDOB.setText(selectedDate)

                    selectedFromDate.set(year, monthOfYear, dayOfMonth)

                    // Reset background color
                    binding.etDOB.setBackgroundResource(R.drawable.et_unfocused_bg)

                },
                selectedFromDate.get(Calendar.YEAR),
                selectedFromDate.get(Calendar.MONTH),
                selectedFromDate.get(Calendar.DAY_OF_MONTH)
            )

            // Set the minimum date to 18 years ago
            datepickerdialog.datePicker.maxDate = eighteenYearsAgo

            datepickerdialog.setOnDismissListener {
                binding.etDOB.setBackgroundResource(R.drawable.et_unfocused_bg)
            }

            datepickerdialog.show()
        }

        //Image ripple effect
        binding.ivUploadPic.apply {
            background = createRippleDrawable(
                this@SetProfileActivity,
                binding.ivUploadPic,
                ContextCompat.getDrawable(this@SetProfileActivity, R.drawable.set_profile_camera)
            )
            setOnClickListener {
                showImageSourceDialog()
            }
        }

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@SetProfileActivity,this,ContextCompat.getDrawable(
                this@SetProfileActivity,R.drawable.login_arrow_back
            ))
            setOnClickListener {
                finish()
            }
        }



        binding.apply {
            setTextChangeListener(etFirstName, etLastName,etPhoneNumber,etEmail,etDOB,etPinCode,etArea,etTown,etDistrict,etState)
        }

        binding.apply {
            btnDone.setOnClickListener {
                if (etFirstName.text.toString().isEmpty())
                {
                    Toast.makeText(this@SetProfileActivity, "First name is required!", Toast.LENGTH_SHORT).show()
                    etFirstName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etLastName.text.toString().isEmpty())
                {
                    Toast.makeText(this@SetProfileActivity, "Last Name is required!", Toast.LENGTH_SHORT).show()
                    etLastName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etPhoneNumber.text.toString().isEmpty())
                {
                    Toast.makeText(this@SetProfileActivity, "Phone number is required!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPhoneNumber.text.toString().trim().length<10){
                    Toast.makeText(this@SetProfileActivity, "Invalid phone number!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().isEmpty())
                {
                    Toast.makeText(this@SetProfileActivity, "Email is required!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().isNotEmpty()
                    && !Patterns.EMAIL_ADDRESS.matcher(etEmail.text.toString().trim()).matches())
                {
                    Toast.makeText(this@SetProfileActivity, "Email is invalid!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etDOB.text.toString().isEmpty())
                {
                    Toast.makeText(this@SetProfileActivity, "Date of Birth is required!", Toast.LENGTH_SHORT).show()
                    etDOB.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPinCode.text.toString().trim().isEmpty()){
                    Toast.makeText(this@SetProfileActivity, "Pin Code is required!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPinCode.text.toString().trim().length<6){
                    Toast.makeText(this@SetProfileActivity, "Enter 6 digit pin code!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etArea.text.toString().trim().isEmpty()){
                    Toast.makeText(this@SetProfileActivity, "Area is required!", Toast.LENGTH_SHORT).show()
                    etArea.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etTown.text.toString().trim().isEmpty()){
                    Toast.makeText(this@SetProfileActivity, "Town is required!", Toast.LENGTH_SHORT).show()
                    etTown.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etDistrict.text.toString().trim().isEmpty()){
                    Toast.makeText(this@SetProfileActivity, "District is required!", Toast.LENGTH_SHORT).show()
                    etDistrict.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etState.text.toString().trim().isEmpty()){
                    Toast.makeText(this@SetProfileActivity, "State is required!", Toast.LENGTH_SHORT).show()
                    etState.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else{
                    showLoaderWithTextOnButton(clLoaderText,tvLoader,"Saving...",0)
                    btnDone.text = ""

                    setProfileApiCall()
                }

            }
        }

        /*binding.apply {
            etPinCode.doAfterTextChanged {
                if(etPinCode.text.toString().trim().length==6){

                    val pincode=binding.etPinCode.text.toString().trim()
                    val address = getAddressFromPincode(pincode, llLoaderPincode)

                    if (address != null) {
                        // Use the address object as needed
                        val addressLine = address.getAddressLine(0)
                        val town = address.locality
                        val district0 = address.subAdminArea
                        val district = if(district0.contains("Division")) district0.replace("Division","") else district0

                        val state = address.adminArea
                        val country = address.countryName
                        val postalCode = address.postalCode

                        val fullAddress = """
                            ${address.subLocality}
                            ${address.featureName}
                Address Line: $addressLine
                Town: $town
                District: $district
                State: $state
                Country: $country
                Postal Code: $postalCode
                Latitude: ${address.latitude}
                Longitude: ${address.longitude}
            """.trimIndent()

                        etTown.setText("$town")
                        etDistrict.setText("$district")
                        etState.setText("$state")
                        lat=address.latitude
                        long=address.longitude
                        cityName=town


                        Log.d("TAG63633663", "fullAddress:$fullAddress ") // Replace with your logic to use the address
                        llLoaderPincode.visibility=View.INVISIBLE
                    } else {
                        Log.d("TAG63633663","Please check your pincode: $pincode")
                        Toast.makeText(this@SetProfileActivity, "Please check your pincode", Toast.LENGTH_SHORT).show()
                        llLoaderPincode.visibility=View.INVISIBLE
                    }
                }
            }
        }*/


        binding.apply {
            etPinCode.doAfterTextChanged {
                if(etPinCode.text.toString().trim().length==6){

                    val pincode=etPinCode.text.toString().trim()
                    llLoaderPincode.visibility=View.VISIBLE
                    LoginApiHelper.pincodeApiCall(this@SetProfileActivity,""+pincode){ pincodeAddressRes->
                        if(pincodeAddressRes!=null){
                            val addressesList=pincodeAddressRes.result
                            Log.d("MyTAG", "Edit profileApiCall: ${pincodeAddressRes?.message}")

                            if(addressesList.isNotEmpty()){
                                Log.d("MyTAG", "Edit profileApiCall: ${addressesList}")
                                val address=addressesList[0]
                                if(address.provinceId!=null && address.districtId!=null && address.stateId!=null){
                                    etArea.setText(address.postalLocation)
                                    etTown.setText(address.province)
                                    etDistrict.setText(address.district)
                                    etState.setText(address.state)

                                    lat=(address.latitude).toDouble()
                                    long=(address.longitude).toDouble()
                                    cityName=address.province


                                    if(addressesList.size>1){

                                        Log.d("TAG6322799", "2nd addressesList: ${addressesList}")
                                        (rvAddresses.adapter as AddressesListAdapter).apply {
                                            clearAll()
                                            addAll(addressesList)
                                        }
                                        tvMoreAddress.apply {
                                            visibility=View.VISIBLE
                                            setOnClickListener {
                                                if(rvAddresses.visibility==View.VISIBLE){
                                                    switchAddressUI(true)
                                                }
                                                else{
                                                    switchAddressUI(false)
                                                }
                                            }
                                        }
                                    }
                                    else{
                                        rvAddresses.visibility=View.GONE
                                        tvMoreAddress.visibility=View.GONE
                                    }
                                }
                                else{
                                    clearAddress()
                                    Log.d("TAG6366636", "pincodeApiCall: Error4")
                                    Toast.makeText(this@SetProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            else{
                                clearAddress()
                                Log.d("TAG6366636", "pincodeApiCall: Error3")
                                Toast.makeText(this@SetProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
                            }

                            llLoaderPincode.visibility=View.INVISIBLE
                        }
                        else{
                            llLoaderPincode.visibility=View.INVISIBLE
                            Toast.makeText(this@SetProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
                            Log.d("TAG6366636", "pincodeApiCall: Error2")
                            clearAddress()
                        }
                    }

                }
                else{
                    Log.d("TAG6366636", "pincodeApi no call")
                    clearAddress()
                }
            }
        }

        val str = binding.tvTerms.text
        val ss = SpannableString(str)
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@SetProfileActivity, TermsConditionsActivity::class.java)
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
                    ds.bgColor = ContextCompat.getColor(this@SetProfileActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }

        val clickableSpan2: ClickableSpan = object : ClickableSpan() {
            var isHighlighted = false // Variable to track highlighting state
            override fun onClick(textView: View) {
                val intent = Intent(this@SetProfileActivity, PrivacyPolicyActivity::class.java)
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
                    ds.bgColor = ContextCompat.getColor(this@SetProfileActivity, R.color.color_dark_highlight)
                } else {
                    ds.bgColor = Color.TRANSPARENT
                }
            }
        }
        ss.setSpan(clickableSpan, 15, 27, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        ss.setSpan(clickableSpan2, 30, 44, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        binding.tvTerms.text = ss
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = ContextCompat.getColor(this@SetProfileActivity,R.color.color_dark_highlight)

    }


    private fun setupRecyclerView() {
        binding.apply {
            rvAddresses.apply {
                layoutManager = LinearLayoutManager(
                    this@SetProfileActivity,
                    LinearLayoutManager.VERTICAL, false)
                adapter = AddressesListAdapter(this@SetProfileActivity, mutableListOf(),this@SetProfileActivity)
            }
        }
    }


    private fun showImageSourceDialog() {
//        val options = arrayOf("Choose from Gallery", "Camera", "Cancel")

        val builder = AlertDialog.Builder(this)

        R.layout.layout_custom_document_source_dialog
        val docSourceBinding= LayoutCustomDocumentSourceDialogBinding
            .inflate(layoutInflater)
        builder.setView(docSourceBinding.root)

        docSourceBinding.tvPdf.visibility=View.GONE
        docSourceBinding.vDivider.visibility=View.GONE
        val dialog = builder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        docSourceBinding.tvCamera.setOnClickListener {
            openCamera()
            dialog.dismiss()
        }
        docSourceBinding.tvGallery.setOnClickListener {
            openGallery()
            dialog.dismiss()
        }
        /*docSourceBinding.tvPdf.setOnClickListener {
            openStorage()
            dialog.dismiss()
        }*/
        docSourceBinding.tvCancelBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun openCamera() {
        if (hasCameraPermission()) {

            val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}", ".jpg", this.cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            imageUri = FileProvider.getUriForFile(this, "com.yallaseva.provider", tmpFile)
            getImage.launch(imageUri)

        } else {
            requestCameraPermission()
        }
    }

    private var imageUri : Uri? = null
    private val getImage = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        it?.let {
            if(it){
                imageUri?.let {
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    val r = this.convertContentFilePath_To_FilePath(it)
                    val filee = File(r?.path)


                    CoroutineScope(Dispatchers.Main).launch {
                        val defUrl = async { AmazonS3Uploader.uploadFile(filee,1,this@SetProfileActivity) }
                        defUrl.join()
                        val url = defUrl.await()
                        uploadedPicUrl=url.toString()

                        Glide.with(this@SetProfileActivity)
                            .load(imageUri)
                            .placeholder(R.drawable.loading_gif)
                            .error(R.drawable.img_gray)
                            .into(binding.ivProfilePic)

                        binding.pbLoaderPic.visibility=View.GONE
                    }
                }
            }
        }
    }

    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {

                GALLERY_PERMISSION_REQUEST -> {
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    data?.data?.let {
                        val file = this.convertContentFilePath_To_FilePath(it)
                        val nFile = file?.path.let { File(it) }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url =  AmazonS3Uploader.uploadFile(nFile,1,this@SetProfileActivity)
                            uploadedPicUrl=url.toString()
                            binding.pbLoaderPic.visibility=View.GONE
                            Log.d("GChoseProfilePicUrl", "GChoseProfilePicUrl: $url")
                        }
                    }
                    val selectedImageUri = data?.data
                    if (selectedImageUri != null) {
                        val selectedBitmap: Bitmap =
                            MediaStore.Images.Media.getBitmap(this.contentResolver, selectedImageUri)
                        binding.ivProfilePic.setImageBitmap(selectedBitmap)
                    } else {
                        Log.e("PersonalInfoFragment", "Selected image URI is null")
                    }

                }

            }
        }
    }

    private fun selectedGenderIs(checkBox: CheckBox) {
        binding.cbGenderMale.isChecked=false
        binding.cbGenderFemale.isChecked=false
        binding.cbGenderOther.isChecked=false

        checkBox.isChecked=true

    }

    private var isApiCallInProgress = false // Add this variable to track if the API call is already in progress

    private fun setProfileApiCall() {
        if (!isApiCallInProgress) { // Check if the API call is not already in progress
            isApiCallInProgress = true // Set the flag to indicate that the API call is in progress

            setProfileViewModel.setProfileLiveData.observe(this, Observer { setProfileRes->
                Log.d("MyTAG", "setProfileApiCall: ${setProfileRes?.message}")

                showLoaderWithTextOnButton(binding.clLoaderText, binding.tvLoader, "", 1)
                binding.btnDone.text = "Done"

                Toast.makeText(this, "Profile setup successful.", Toast.LENGTH_SHORT).show()

                sharedPreferencesHelper.putString("KeyIsProfileSetupDone", "true")
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            })

            setProfileViewModel.errorLiveData.observe(this, Observer { errorMessage ->
                Log.d("MyTAG", "setProfileApiCallError: $errorMessage")
                showLoaderWithTextOnButton(binding.clLoaderText, binding.tvLoader, "", 1)
                binding.btnDone.text = "Done"

                var errorMessage = errorMessage.replaceFirstChar { it -> it.uppercase() }
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()

                isApiCallInProgress = false // Reset the flag since the API call is finished
            })

            val setProfileReq = SetProfileReq(
                "" + binding.tvCountryCode.selectedCountryCode,
                "" + binding.etDOB.text.toString().trim(),
                "" + binding.etEmail.text.toString().trim(),
                "" + binding.etFirstName.text.toString().trim(),
                "" + gender,
                binding.etLastName.text.toString().trim(),
                lat,
                long,
                ""+(if(""+cityName=="" || ""+cityName=="null") ""+binding.etDistrict.text.toString().trim() else cityName),
                "" + binding.etPhoneNumber.text.toString().trim(),
                1,
                "" + uploadedPicUrl

                ,""+binding.etPinCode.text.toString().trim()

                ,""+binding.etDistrict.text.toString().trim()
                ,""+binding.etArea.text.toString().trim()
                ,""+binding.etState.text.toString().trim()
                ,""+binding.etTown.text.toString().trim()
            )
            setProfileViewModel.setProfileData(token, setProfileReq)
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



    private fun clearAddress() {
        binding.apply {
            etArea.setText("")
            etTown.setText("")
            etDistrict.setText("")
            etState.setText("")
            tvMoreAddress.visibility=View.GONE
            rvAddresses.visibility=View.GONE
            (rvAddresses.adapter as AddressesListAdapter).clearAll()
            switchAddressUI(true)
        }
    }

    private fun switchAddressUI(expand:Boolean) {
        binding.apply {
            val arrowDown = ContextCompat.getDrawable(this@SetProfileActivity, R.drawable.ic_arrow_down)
            val arrowUp = ContextCompat.getDrawable(this@SetProfileActivity, R.drawable.ic_arrow_up)

            when(expand){
                true-> {
                    rvAddresses.visibility=View.GONE
                    tvMoreAddress.text="More"

                    tvMoreAddress.setCompoundDrawablesWithIntrinsicBounds(
                        null,null,arrowDown,null)
                }
                false-> {
                    rvAddresses.visibility=View.VISIBLE
                    tvMoreAddress.text="Less"
                    tvMoreAddress.setCompoundDrawablesWithIntrinsicBounds(
                        null,null,arrowUp,null)
                }
            }
        }
    }



    override fun onAddressClick(address: Address) {
        binding.apply {
            etArea.setText(address.postalLocation)
            etTown.setText(address.province)
            etDistrict.setText(address.district)
            etState.setText(address.state)

            lat=(address.latitude).toDouble()
            long=(address.longitude).toDouble()
            cityName=address.province
        }
        switchAddressUI(true)
    }

}