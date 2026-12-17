package com.yallaseva.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.yallaseva.databinding.FragmentHomeSearchBinding
import com.yallaseva.ui.activities.BaseFragment
import com.yallaseva.ui.activities.CategoriesActivity
import com.yallaseva.ui.activities.LoginActivity
import com.yallaseva.ui.activities.ProvidersListActivity
import com.yallaseva.ui.activities.ProvidersPhoneBookActivity
import com.yallaseva.ui.activities.SetProfileActivity
import com.yallaseva.utils.SharedPreferencesHelper

class HomeSearchFragment : BaseFragment() {
    lateinit var binding:FragmentHomeSearchBinding
    lateinit var sharedPreferencesHelper:SharedPreferencesHelper
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentHomeSearchBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())

        binding.tvImmediateService.setOnClickListener {
            val intent=Intent(requireContext(), ProvidersListActivity::class.java)
            startActivity(intent)
        }
        binding.tvAppointment.setOnClickListener {
            val intent=Intent(requireContext(), CategoriesActivity::class.java)
            startActivity(intent)
        }
        binding.tvPersonsPhonebook.setOnClickListener {
            val intent=Intent(context,ProvidersPhoneBookActivity::class.java)
            startActivity(intent)
        }

        val setProfileIntent=Intent(context, SetProfileActivity::class.java)
        val loginIntent=Intent(context, LoginActivity::class.java)
        when(loginAndSetProfileStatus(sharedPreferencesHelper)){
            300-> {
                binding.tvImmediateService.setOnClickListener{startActivity(setProfileIntent)}
                binding.tvAppointment.setOnClickListener{startActivity(setProfileIntent)}
                binding.tvPersonsPhonebook.setOnClickListener{startActivity(setProfileIntent)}
            }
            400-> {
                binding.tvImmediateService.setOnClickListener{startActivity(loginIntent)}
                binding.tvAppointment.setOnClickListener{startActivity(loginIntent)}
                binding.tvPersonsPhonebook.setOnClickListener{startActivity(loginIntent)}
            }
        }

            return binding.root
    }
}