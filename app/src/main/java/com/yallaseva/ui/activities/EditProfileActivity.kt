package com.yallaseva.ui.activities

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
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
import com.yallaseva.R
import com.yallaseva.adapters.AddressesListAdapter
import com.yallaseva.databinding.ActivityEditProfileBinding
import com.yallaseva.databinding.LayoutChangeEmailDialogBinding
import com.yallaseva.databinding.LayoutChangePhoneDialogBinding
import com.yallaseva.databinding.LayoutCustomDocumentSourceDialogBinding
import com.yallaseva.models_api.auth.change.email.req.ChangeEmailReq
import com.yallaseva.models_api.auth.change.phone.req.ChangePhoneReq
import com.yallaseva.models_api.auth.change.phone.res.ChangePhoneRes
import com.yallaseva.models_api.auth.change.verify_email.req.VerifyEmailReq
import com.yallaseva.models_api.auth.change.verify_phone.req.VerifyPhoneReq
import com.yallaseva.models_api.auth.change.verify_phone.res.VerifyPhoneRes
import com.yallaseva.models_api.auth.edit_profile.req.EditProfileReq
import com.yallaseva.models_api.auth.pincode.res.Address
import com.yallaseva.utils.AmazonS3Uploader
import com.yallaseva.utils.SharedPreferencesHelper
import com.yallaseva.view_models.EditProfileViewModel
import com.yallaseva.view_models.api_helpers.LoginApiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class EditProfileActivity : BaseActivity(), AddressesListAdapter.OnAddressClickListener {
    lateinit var binding: ActivityEditProfileBinding
    var selectedBirthDate: Calendar = Calendar.getInstance()
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    lateinit var editProfileViewModel: EditProfileViewModel
//    lateinit var profileViewModel:ProfileViewModel
    lateinit var token:String
    var lat=0.0
    var long=0.0
    var cityName=""

    var gender="male"


    var uploadedPicUrl=""
    val PIC_CROP = 1
    private val CAMERA_PERMISSION_REQUEST = 100
    private val GALLERY_PERMISSION_REQUEST = 101
    private val GALLERY_PERMISSION_REQUEST_CROPPED = 112

    @RequiresApi(Build.VERSION_CODES.P)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightStatusBar()
        //fullScreen()
        checkNotificationPermission()

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
        editProfileViewModel= ViewModelProvider(this).get(EditProfileViewModel::class.java)
//        profileViewModel= ViewModelProvider(this).get(ProfileViewModel::class.java)


        token=sharedPreferencesHelper.getString("KeyToken","")
//        lat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
//        long=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()
//        cityName=sharedPreferencesHelper.getString("KeyCurrentCity","").toString()


        setupRecyclerView()

        profileApiCall()

        /*binding.tvGenderMale.apply {
            background=createRippleDrawable(this@EditProfileActivity,this,
                ContextCompat.getDrawable(this@EditProfileActivity,R.drawable.et_changeable_bg))
        }*/
        binding.tvCountryCode.registerCarrierNumberEditText(binding.etPhoneNumber)

        binding.etPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if(hasFocus){
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_focused_bg)
            }
            else{
                binding.llPhoneNumber.setBackgroundResource(R.drawable.et_unfocused_bg)
            }
        }

        binding.tvChangePhone.apply {
            background=createRippleRadiusDrawable(this@EditProfileActivity,this,
                null,10)
            setOnClickListener {
                showChangePhoneDialog(binding.etPhoneNumber.text.toString())
            }
        }
        binding.tvChangeEmail.apply {
            background=createRippleRadiusDrawable(this@EditProfileActivity,this,
                null,10)
            setOnClickListener {
                showChangeEmailDialog(binding.etEmail.text.toString())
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

                    selectedBirthDate.set(year, monthOfYear, dayOfMonth)

                    // Reset background color
                    binding.etDOB.setBackgroundResource(R.drawable.et_unfocused_bg)

                },
                selectedBirthDate.get(Calendar.YEAR),
                selectedBirthDate.get(Calendar.MONTH),
                selectedBirthDate.get(Calendar.DAY_OF_MONTH)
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
                this@EditProfileActivity,
                binding.ivUploadPic,
                ContextCompat.getDrawable(this@EditProfileActivity, R.drawable.set_profile_camera)
            )
            setOnClickListener {
                showImageSourceDialog()
            }
        }

        binding.ivBackBtn.apply {
            background=createRippleDrawable(this@EditProfileActivity,this,
                ContextCompat.getDrawable(
                this@EditProfileActivity,R.drawable.login_arrow_back))
            setOnClickListener {
                finish()
            }
        }



        binding.apply {
            setTextChangeListener(etFirstName, etLastName,etPhoneNumber,etEmail,etDOB,etPinCode,etArea,etTown,etDistrict,etState)
        }


        binding.apply {
            btnSave.setOnClickListener {
                if (etFirstName.text.toString().trim().isEmpty())
                {
                    Toast.makeText(this@EditProfileActivity, "First name is required!", Toast.LENGTH_SHORT).show()
                    etFirstName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etLastName.text.toString().trim().isEmpty())
                {
                    Toast.makeText(this@EditProfileActivity, "Last Name is required!", Toast.LENGTH_SHORT).show()
                    etLastName.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etPhoneNumber.text.toString().trim().isEmpty())
                {
                    Toast.makeText(this@EditProfileActivity, "Phone number is required!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPhoneNumber.text.toString().trim().length<10){
                    Toast.makeText(this@EditProfileActivity, "Invalid phone number!", Toast.LENGTH_SHORT).show()
                    etPhoneNumber.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().trim().isEmpty())
                {
                    Toast.makeText(this@EditProfileActivity, "Email is required!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etEmail.text.toString().trim().isNotEmpty()
                    && !Patterns.EMAIL_ADDRESS.matcher(etEmail.text.toString().trim()).matches())
                {
                    Toast.makeText(this@EditProfileActivity, "Email is invalid!", Toast.LENGTH_SHORT).show()
                    etEmail.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if (etDOB.text.toString().trim().isEmpty())
                {
                    Toast.makeText(this@EditProfileActivity, "Date of Birth is required!", Toast.LENGTH_SHORT).show()
                    etDOB.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }

                else if(etPinCode.text.toString().trim().isEmpty()){
                    Toast.makeText(this@EditProfileActivity, "Pin Code is required!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etPinCode.text.toString().trim().length<6){
                    Toast.makeText(this@EditProfileActivity, "Enter 6 digit pin code!", Toast.LENGTH_SHORT).show()
                    etPinCode.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etArea.text.toString().trim().isEmpty()){
                    Toast.makeText(this@EditProfileActivity, "Area is required!", Toast.LENGTH_SHORT).show()
                    etArea.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etTown.text.toString().trim().isEmpty()){
                    Toast.makeText(this@EditProfileActivity, "Town is required!", Toast.LENGTH_SHORT).show()
                    etTown.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etDistrict.text.toString().trim().isEmpty()){
                    Toast.makeText(this@EditProfileActivity, "District is required!", Toast.LENGTH_SHORT).show()
                    etDistrict.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else if(etState.text.toString().trim().isEmpty()){
                    Toast.makeText(this@EditProfileActivity, "State is required!", Toast.LENGTH_SHORT).show()
                    etState.apply {
                        isSelected=true
                        focusOnView(this,scrollView)
                    }
                }
                else{
                    showLoaderWithTextOnButton(clLoaderText,tvLoader,"Saving...",0)
                    btnSave.text = ""

                    editProfileApiCall()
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
                        Toast.makeText(this@EditProfileActivity, "Please check your pincode", Toast.LENGTH_SHORT).show()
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
                    LoginApiHelper.pincodeApiCall(this@EditProfileActivity,""+pincode){ pincodeAddressRes->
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
                                    Toast.makeText(this@EditProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            else{
                                clearAddress()
                                Log.d("TAG6366636", "pincodeApiCall: Error3")
                                Toast.makeText(this@EditProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
                            }

                            llLoaderPincode.visibility=View.INVISIBLE
                        }
                        else{
                            llLoaderPincode.visibility=View.INVISIBLE
                            Toast.makeText(this@EditProfileActivity, "Please check your pincode!", Toast.LENGTH_SHORT).show()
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



    }


    private fun setupRecyclerView() {
        binding.apply {
            rvAddresses.apply {
                layoutManager = LinearLayoutManager(
                    this@EditProfileActivity,
                    LinearLayoutManager.VERTICAL, false)
                adapter = AddressesListAdapter(this@EditProfileActivity, mutableListOf(),this@EditProfileActivity)
            }
        }
    }


    private fun showChangeEmailDialog(emailId: String) {
        val builder = AlertDialog.Builder(this)
        //builder.setTitle("Alert!")

        R.layout.layout_change_email_dialog
        val dialogBinding= LayoutChangeEmailDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        dialogBinding.etEmailId.setText(""+emailId)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialogBinding.apply {
            setTextChangeListener(etEmailId,etOtp)
        }

        dialogBinding.tvVerifyBtn.setOnClickListener {
            if (dialogBinding.etEmailId.text.toString().trim().isEmpty())
            {
                Toast.makeText(this, "Email is required!", Toast.LENGTH_SHORT).show()
                dialogBinding.etEmailId.isSelected=true
            }
            else if (dialogBinding.etEmailId.text.toString().trim().isNotEmpty()
                && !Patterns.EMAIL_ADDRESS.matcher(dialogBinding.etEmailId.text.toString().trim()).matches())
            {
                Toast.makeText(this, "Email is invalid!", Toast.LENGTH_SHORT).show()
                dialogBinding.etEmailId.isSelected=true
            }
            else{
                dialogBinding.etEmailId.isClickable=false
                dialogBinding.etEmailId.isFocusable=false
                dialogBinding.etEmailId.isCursorVisible=false
                changeEmailApiCall(dialogBinding.etEmailId.text.toString().trim(),dialogBinding,dialog)
                //dialog.dismiss()
            }

        }
        dialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun changeEmailApiCall(
        email:String,
        dialogBinding: LayoutChangeEmailDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.changeEmailLiveData.observe(this, Observer { changeEmailRes->
            Log.d("MyTAG", "changeEmailApiCall: ${changeEmailRes?.message}")
            dialogBinding.llOtp.visibility=View.VISIBLE
            dialogBinding.tvVerifyBtn.apply {
                setText("Verify")
                setOnClickListener {
                    if(dialogBinding.etOtp.text.toString().trim().length<6)
                    {
                        Toast.makeText(
                            this@EditProfileActivity,
                            "Enter 6 digit OTP",
                            Toast.LENGTH_SHORT
                        ).show()

                        dialogBinding.etOtp.isSelected=true
                    }
                    else{
                        verifyEmailApiCall(email,changeEmailRes?.data?.otp_token,dialogBinding,dialog)
                    }
                }
            }


            Toast.makeText(this, "New OTP sent on given email.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorChangeEmailLiveData.observe(this,Observer{ errorMessage->
            Log.d("MyTAG", "changeEmailApiCallError: $errorMessage")

            dialogBinding.etEmailId.isClickable=true
            dialogBinding.etEmailId.isFocusable=true
            dialogBinding.etEmailId.isCursorVisible=true
            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$email")

        val changeEmailReq=ChangeEmailReq(email)

        editProfileViewModel.changeEmailData(""+token,changeEmailReq)


    }

    private fun verifyEmailApiCall(
        email: String,
        otpToken: String?,
        dialogBinding: LayoutChangeEmailDialogBinding,
        dialog: AlertDialog
    ) {

        editProfileViewModel.verifyEmailLiveData.observe(this, Observer { verifyEmailRes->
            Log.d("MyTAG", "verifyEmailApiCall: ${verifyEmailRes?.message}")

            binding.etEmail.setText(""+email)
            dialog.dismiss()
            Toast.makeText(this, "Email changed successfully.", Toast.LENGTH_SHORT).show()

        })

        editProfileViewModel.errorVerifyEmailLiveData.observe(this,Observer{ errorMessage->
            Log.d("MyTAG", "verifyEmailApiCall: $errorMessage")

            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", "$email")

        val verifyEmailReq= VerifyEmailReq(email,""+dialogBinding.etOtp.text)

        editProfileViewModel.verifyEmailData(""+otpToken,verifyEmailReq)


    }

    private fun showChangePhoneDialog(phoneNumber:String) {
        val builder = AlertDialog.Builder(this)
        //builder.setTitle("Alert!")

        R.layout.layout_change_phone_dialog
        val dialogBinding= LayoutChangePhoneDialogBinding
            .inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        dialogBinding.etMobile.setText(""+phoneNumber)
        //alertDialogBinding.tvPositiveBtn.setTextColor(Color.RED)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        dialogBinding.apply {
            setTextChangeListener(etMobile,etOtp)
        }
        dialogBinding.tvVerifyBtn.setOnClickListener {
            if (dialogBinding.etMobile.text.toString().trim().isEmpty())
            {
                Toast.makeText(this, "Phone number is required!", Toast.LENGTH_SHORT).show()
                dialogBinding.etMobile.isSelected=true
            }
            else if(dialogBinding.etMobile.text.toString().trim().length<10){
                Toast.makeText(this, "Invalid phone number!", Toast.LENGTH_SHORT).show()
                dialogBinding.etMobile.isSelected=true
            }
            else{
                dialogBinding.etMobile.isClickable=false
                dialogBinding.etMobile.isFocusable=false
                dialogBinding.etMobile.isCursorVisible=false
                changePhoneApiCall("91",dialogBinding.etMobile.text.toString().trim(),dialogBinding,dialog)
                //dialog.dismiss()
            }

        }
        dialogBinding.tvNegativeBtn.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun changePhoneApiCall(
        countryCode: String,
        mobile: String,
        dialogBinding: LayoutChangePhoneDialogBinding,
        dialog: AlertDialog
    ) {
        val changePhoneObserver = object : Observer<ChangePhoneRes?> {
            override fun onChanged(changePhoneRes: ChangePhoneRes?) {
                Log.d("MyTAG", "changePhoneApiCall: ${changePhoneRes?.message}")
                dialogBinding.llOtp.visibility = View.VISIBLE
                dialogBinding.tvVerifyBtn.apply {
                    text = "Verify"
                    setOnClickListener {
                        if (dialogBinding.etOtp.text.toString().trim().length < 6) {
                            Toast.makeText(
                                this@EditProfileActivity,
                                "Enter 6 digit OTP",
                                Toast.LENGTH_SHORT
                            ).show()
                            dialogBinding.etOtp.isSelected=true
                        } else {
                            verifyPhoneApiCall(
                                countryCode,
                                mobile,
                                changePhoneRes?.data?.otp_token,
                                dialogBinding,
                                dialog
                            )
                        }
                    }
                }
                Toast.makeText(this@EditProfileActivity, "New OTP sent on given mobile.", Toast.LENGTH_SHORT).show()

                // Remove the observer after receiving the update
                editProfileViewModel.changePhoneLiveData.removeObserver(this)
            }
        }

        val errorChangePhoneObserver = object : Observer<String?> {
            override fun onChanged(errorMessage: String?) {
                Log.d("MyTAG", "changePhoneApiCallError: $errorMessage")
                dialogBinding.etMobile.isClickable = true
                dialogBinding.etMobile.isFocusable = true
                dialogBinding.etMobile.isCursorVisible = true
                Toast.makeText(this@EditProfileActivity, errorMessage, Toast.LENGTH_SHORT).show()

                // Remove the observer after receiving the update
                editProfileViewModel.errorChangePhoneLiveData.removeObserver(this)
            }
        }

        editProfileViewModel.changePhoneLiveData.observe(this, changePhoneObserver)
        editProfileViewModel.errorChangePhoneLiveData.observe(this, errorChangePhoneObserver)

        Log.d("MyTAG", "$countryCode $mobile")

        val changePhoneReq = ChangePhoneReq(countryCode, mobile)

        editProfileViewModel.changePhoneData(token, changePhoneReq)
    }


    private fun verifyPhoneApiCall(
        countryCode: String,
        mobile: String,
        otpToken: String?,
        dialogBinding: LayoutChangePhoneDialogBinding,
        dialog: AlertDialog
    ) {
        val phoneObserver = object : Observer<VerifyPhoneRes?> {
            override fun onChanged(verifyPhoneRes: VerifyPhoneRes?) {
                Log.d("MyTAG", "verifyPhoneApiCall: ${verifyPhoneRes?.message}")
                binding.etPhoneNumber.setText(mobile)
                dialog.dismiss()
                Toast.makeText(this@EditProfileActivity, "Phone number changed successfully.", Toast.LENGTH_SHORT).show()

                // Remove the observer after receiving the update
                editProfileViewModel.verifyPhoneLiveData.removeObserver(this)
            }
        }

        val errorObserver = object : Observer<String?> {
            override fun onChanged(errorMessage: String?) {
                Log.d("MyTAG", "verifyPhoneApiCall: $errorMessage")
                Toast.makeText(this@EditProfileActivity, errorMessage, Toast.LENGTH_SHORT).show()

                // Remove the observer after receiving the update
                editProfileViewModel.errorVerifyPhoneLiveData.removeObserver(this)
            }
        }

        editProfileViewModel.verifyPhoneLiveData.observe(this, phoneObserver)
        editProfileViewModel.errorVerifyPhoneLiveData.observe(this, errorObserver)

        Log.d("MyTAG", "$countryCode $mobile")

        val verifyPhoneReq = VerifyPhoneReq(countryCode, mobile, dialogBinding.etOtp.text.toString().trim())

        editProfileViewModel.verifyPhoneData(otpToken ?: "", verifyPhoneReq)
    }



    private fun sendChangedDataToActivity(s: String) {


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
        docSourceBinding.tvGalleryCrop.apply {
            visibility=View.VISIBLE
            docSourceBinding.vDividerCrop.visibility=View.VISIBLE
            setOnClickListener {
                openGalleryCrop()
                dialog.dismiss()
            }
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

            val tmpFile = File.createTempFile("tmp_image_file_${System.currentTimeMillis()}",
                ".jpg", this.cacheDir).apply {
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
                        val defUrl = async { AmazonS3Uploader.uploadFile(filee,1,this@EditProfileActivity) }
                        defUrl.join()
                        val url = defUrl.await()
                        uploadedPicUrl=url.toString()

                        Glide.with(this@EditProfileActivity)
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

    private fun openGalleryCrop() {

        Log.d("TAG5353", "editProfileApiCall1: $uploadedPicUrl")
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST_CROPPED)
    }
    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_PERMISSION_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                PIC_CROP -> {
                    Log.d("TAG5353", "editProfileApiCall5: $uploadedPicUrl")
                    if (data != null) {
                        // Get the cropped bitmap
                        val extras = data.extras
                        val croppedBitmap = extras?.getParcelable<Bitmap>("data")

                        // Convert the cropped bitmap to a file
                        val croppedFile = bitmapToFile(croppedBitmap)

                        // Upload the cropped image to Amazon S3
                        if (croppedFile != null) {
                            binding.pbLoaderPic.visibility = View.VISIBLE
                            CoroutineScope(Dispatchers.Main).launch {
                                val url = AmazonS3Uploader.uploadFile(croppedFile, 1,this@EditProfileActivity)

                                // Load the cropped image into ivProfilePic
                                Glide.with(this@EditProfileActivity)
                                    .load(url.toString())
                                    .placeholder(R.drawable.loading_gif)
                                    .into(binding.ivProfilePic)

                                // Hide progress bar and update uploadedPicUrl
                                binding.pbLoaderPic.visibility = View.GONE
                                uploadedPicUrl = url.toString()
                                Log.d("GChoseProfilePicUrl", "GChoseProfilePicUrl: $url")

                                Log.d("TAG5353", "editProfileApiCall6: $uploadedPicUrl")
                            }
                        } else {
                            Log.e("EditProfileActivity", "Failed to convert cropped bitmap to file")
                        }

                    }
                }
                GALLERY_PERMISSION_REQUEST -> {
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    data?.data?.let {
                        val file = this.convertContentFilePath_To_FilePath(it)
                        val nFile = file?.path.let { File(it) }

                        CoroutineScope(Dispatchers.Main).launch {
                            val url =  AmazonS3Uploader.uploadFile(nFile,1,this@EditProfileActivity)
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
                GALLERY_PERMISSION_REQUEST_CROPPED -> {

                    Log.d("TAG5353", "editProfileApiCall2: $uploadedPicUrl")
                    binding.pbLoaderPic.visibility=View.VISIBLE
                    val selectedImageUri = data?.data
                    Log.d("TAG5353", "uri>$selectedImageUri")
                    selectedImageUri?.let {
                        performCrop(it)
                    }

                    Log.d("TAG5353", "editProfileApiCall3: $uploadedPicUrl")
                }

            }
        }
    }


    fun getImageUriFromUrl(context: Context, imageUrl: String): Uri? {
        // Assuming the image is already downloaded or available locally
        val file = File(imageUrl)
        return if (file.exists()) {
            FileProvider.getUriForFile(context, context.packageName + ".provider", file)
        } else {
            null
        }
    }

    private fun performCrop(picUri: Uri) {

        try {
            val cropIntent = Intent("com.android.camera.action.CROP")
            // indicate image type and Uri
            val currentTimestamp = System.currentTimeMillis()
            val timestampString = currentTimestamp.toString()
            cropIntent.setDataAndType(picUri, "image/*")
            // set crop properties here
            cropIntent.putExtra("crop", true)
            // indicate aspect of desired crop
            cropIntent.putExtra("aspectX", 1)
            cropIntent.putExtra("aspectY", 1)
            // indicate output X and Y
            cropIntent.putExtra("outputX", 128)
            cropIntent.putExtra("outputY", 128)
            // retrieve data on return
            cropIntent.putExtra("return-data", true)
            // start the activity - we handle returning in onActivityResult
            startActivityForResult(cropIntent, PIC_CROP)
        } // respond to users whose devices do not support the crop action
        catch (anfe: ActivityNotFoundException) {
            // display an error message
            val errorMessage = "Whoops - your device doesn't support the crop action!"
            val toast = Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT)
            toast.show()
        }
    }


    private fun bitmapToFile(bitmap: Bitmap?): File? {
        bitmap?.let {
            val filesDir = applicationContext.filesDir
            val currentTimestamp = System.currentTimeMillis()
            val timestampString = currentTimestamp.toString()
            val imageFile = File(filesDir, "${timestampString}_cropped_image.jpg")

            try {
                val outputStream = FileOutputStream(imageFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
                return imageFile
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return null
    }




    private fun profileApiCall() {
        binding.clLoader.visibility=View.VISIBLE
        binding.lpbLoader.visibility=View.VISIBLE
        token=sharedPreferencesHelper.getString("KeyToken","")

        LoginApiHelper.profileApiCall(this,""+token){ profileRes->
            if(profileRes!=null){
                val profileData=profileRes.data
                Log.d("MyTAG", "Edit profileApiCall: ${profileRes?.message}")
                binding.apply {

                    uploadedPicUrl=profileData.userImg
                    Glide.with(this@EditProfileActivity)
                        .load(uploadedPicUrl)
                        .placeholder(R.drawable.loading_gif)
                        .error(if (profileData.gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                        .into(binding.ivProfilePic)


                    tvCountryCode.setCountryForPhoneCode(profileData.countryCode.toString().trim().toInt())

                    etPhoneNumber.setText(profileData.mobile.toString().trim())

                    etFirstName.setText(profileData.first_name.toString().trim())
                    etLastName.setText(profileData.last_name.toString().trim())
                    etEmail.setText(profileData.email.toString().trim())
                    etPinCode.setText(profileData.pinCode.toString().trim())
                    etArea.setText(profileData.area.toString().trim())
                    etTown.setText(profileData.town.toString().trim())
                    etDistrict.setText(profileData.district.toString().trim())
                    etState.setText(profileData.state.toString().trim())

                    val dobStringUtc=profileData.dob.toString().trim()
                    val dobSimple=reverseDateFormat(dobStringUtc)
                    Log.d("TAG838839393","dobSimple $dobSimple")
                    etDOB.setText(dobSimple)
                    selectedBirthDate = parseDateString(dobSimple)

                    gender=profileData.gender.trim()
                    when(gender){
                        "female"->{selectedGenderIs(binding.cbGenderFemale)}
                        "other"->{selectedGenderIs(binding.cbGenderOther)}
                        else->{selectedGenderIs(binding.cbGenderMale)}
                    }
                }

                binding.clLoader.visibility=View.GONE
                binding.lpbLoader.visibility=View.INVISIBLE
            }
            else{
                binding.clLoader.visibility=View.GONE
                binding.lpbLoader.visibility=View.INVISIBLE
                finish()
            }
        }


    }

    fun reverseDateFormat(inputDate: String): String {
        // List of possible input date formats
        val possibleFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", // UTC/ISO format
            "dd-MM-yyyy",                   // Format with dashes
            "dd/MM/yyyy"                    // Format with slashes
        )

        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) // Target output format

        var parsedDate: Date? = null

        // Try to parse the input date with each format
        for (format in possibleFormats) {
            try {
                val inputFormat = SimpleDateFormat(format, Locale.getDefault())
                parsedDate = inputFormat.parse(inputDate)
                if (parsedDate != null) break // Exit loop if parsing is successful
            } catch (e: ParseException) {
                // Continue to the next format if parsing fails
            }
        }

        // If the date was successfully parsed, format it into the target format
        return if (parsedDate != null) {
            outputFormat.format(parsedDate)
        } else {
            inputDate // Return the original input if parsing failed for all formats
        }
    }


    private fun parseDateString(dateString: String): Calendar {
        val calendar = Calendar.getInstance()

        // Define the format of the received date string
        val dateFormat = if (dateString.contains("/")) {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        } else {
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        }

        try {
            val date = dateFormat.parse(dateString)
            calendar.time = date
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        return calendar
    }

    private fun selectedGenderIs(checkBox: CheckBox) {
        binding.cbGenderMale.isChecked=false
        binding.cbGenderFemale.isChecked=false
        binding.cbGenderOther.isChecked=false

        checkBox.isChecked=true

    }

    private fun editProfileApiCall() {

        editProfileViewModel.editProfileLiveData.observe(this, Observer { editProfileRes->
            Log.d("MyTAG", "editProfileApiCall: ${editProfileRes?.message}")
            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSave.text="Save"

            Log.d("TAG5353", "editProfileApiCall: $uploadedPicUrl")
            Toast.makeText(this, "Profile edited successfully.", Toast.LENGTH_SHORT).show()
            finish()
        })

        editProfileViewModel.errorEditProfileLiveData.observe(this,Observer{ errorMessage->
            Log.d("MyTAG", "editProfileApiCallError: $errorMessage")

            showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
            binding.btnSave.text="Save"

            Toast.makeText(this, ""+errorMessage, Toast.LENGTH_SHORT).show()

        })

        Log.d("MyTAG", ""+binding.tvCountryCode.selectedCountryCode)

        val dobUtc=convertDateFormat(binding.etDOB.text.toString().trim())
        val editProfileReq=EditProfileReq(
            ""+binding.tvCountryCode.selectedCountryCode
            ,""+dobUtc
            ,""+binding.etEmail.text.toString().trim()
            ,""+binding.etFirstName.text.toString().trim()
            ,""+gender
            ,""+binding.etLastName.text.toString().trim()
            ,lat
            ,long
            ,""+(if(""+cityName=="" || ""+cityName=="null") ""+binding.etDistrict.text.toString().trim() else cityName)
            ,""+binding.etPhoneNumber.text.toString().trim()
            ,""+uploadedPicUrl

            ,""+binding.etPinCode.text.toString().trim()

            ,""+binding.etDistrict.text.toString().trim()
            ,""+binding.etArea.text.toString().trim()
            ,""+binding.etState.text.toString().trim()
            ,""+binding.etTown.text.toString().trim()
        )

        editProfileViewModel.editProfileData(""+token,editProfileReq)


    }

    fun convertDateFormat(inputDate: String): String {
        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        // Set the output format to include UTC timezone
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC") // Set to UTC
        }

        val date = inputFormat.parse(inputDate)
        Log.d("TAG838839393", "date UTC $date")

        return outputFormat.format(date)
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
            val arrowDown = ContextCompat.getDrawable(this@EditProfileActivity, R.drawable.ic_arrow_down)
            val arrowUp = ContextCompat.getDrawable(this@EditProfileActivity, R.drawable.ic_arrow_up)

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