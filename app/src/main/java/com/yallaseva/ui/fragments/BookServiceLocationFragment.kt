package com.yallaseva.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.yallaseva.R
import com.yallaseva.databinding.FragmentBookServiceLocationBinding
import com.yallaseva.ui.activities.BaseFragment
import com.yallaseva.ui.activities.ProvidersListActivity
import com.yallaseva.utils.CustomSearchDialog
import com.yallaseva.utils.SharedPreferencesHelper

class BookServiceLocationFragment : BaseFragment() ,CustomSearchDialog.LocationSelectionCallback {
    lateinit var binding: FragmentBookServiceLocationBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper

    var token=""
    var currentLat=0.0
    var currentLong=0.0
    var currentCity=""
    var currentAddress=""
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentBookServiceLocationBinding.inflate(layoutInflater)

//        val bookServiceActivity= activity as BookServiceActivity
//        bookServiceActivity.setCurrentPage(2)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())


        token=sharedPreferencesHelper.getString("KeyToken","")
        currentLat=sharedPreferencesHelper.getString("KeyCurrentLat","0.0").toDouble()
        currentLong=sharedPreferencesHelper.getString("KeyCurrentLong","0.0").toDouble()
        currentAddress=sharedPreferencesHelper.getString("KeyCurrentLocation","")
        currentCity=sharedPreferencesHelper.getString("KeyCurrentCity","")

        binding.etCity.setText(currentCity)
        binding.etArea.setText(currentAddress)


            binding.etCity.setOnClickListener{
                binding.etCity.setBackgroundResource(R.drawable.et_focused_bg)
                val customDialog = CustomSearchDialog(requireContext(),this)
                customDialog.show()
            }


        binding.btnContinue.setOnClickListener {

            if(binding.etCity.text.toString().trim().isEmpty()){
                Toast.makeText(requireContext(), "City is required!", Toast.LENGTH_SHORT).show()
            }
            else if(binding.etArea.text.toString().trim().isEmpty()){
                Toast.makeText(requireContext(), "Area is required!", Toast.LENGTH_SHORT).show()

            }
            else{
                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"Initiating...",0)
                binding.btnContinue.text = ""

                val bundle=Bundle().apply {
                    putString("KeyCategoryId", ""+arguments?.get("KeyCategoryId").toString())
                    putString("KeyCategoryImg", ""+arguments?.get("KeyCategoryImg").toString())
                    putString("KeyCategoryName", ""+arguments?.get("KeyCategoryName").toString())

                    putString("KeyDate", ""+arguments?.get("KeyDate").toString())
                    putString("KeyTime", ""+arguments?.get("KeyTime").toString())
                    putString("KeyPeriod", ""+arguments?.get("KeyPeriod").toString())
                    putString("KeyAddress", ""+binding.etCity.text.toString())
                }


                val intent=Intent(requireContext(), ProvidersListActivity::class.java)
                intent.putExtras(bundle)
                startActivity(intent)

                showLoaderWithTextOnButton(binding.clLoaderText,binding.tvLoader,"",1)
                binding.btnContinue.text = "Continue"
            }
        }

        return binding.root
    }

    override fun onLocationSelected(location: String) {
        binding.etCity.setBackgroundResource(R.drawable.et_unfocused_bg)
        var arrLocation=location.split(", ")
        var size=arrLocation.size
        if(size>=3)
        {
            val country=arrLocation[size-1]
            val state=arrLocation[size-2]
            val city=arrLocation[size-3]

            val area=arrLocation[0]

            binding.etCity.setText(city)
            currentCity=city
            binding.etArea.setText(location)
        }

    }




}