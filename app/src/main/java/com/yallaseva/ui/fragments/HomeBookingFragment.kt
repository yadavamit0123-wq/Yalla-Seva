package com.yallaseva.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.yallaseva.databinding.FragmentHomeBookingBinding
import com.yallaseva.ui.activities.BaseFragment
import com.yallaseva.ui.activities.HomeActivity
import com.yallaseva.ui.activities.LoginActivity
import com.yallaseva.ui.activities.SetProfileActivity
import com.yallaseva.utils.SharedPreferencesHelper
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class HomeBookingFragment : BaseFragment() {
    lateinit var binding:FragmentHomeBookingBinding
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentHomeBookingBinding.inflate(layoutInflater)

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(requireContext())



        return binding.root
    }



    val onPageChangeCallback = object : ViewPager2.OnPageChangeCallback(){
        override fun onPageScrollStateChanged(state: Int) {
            super.onPageScrollStateChanged(state)
            //binding.vpMyRequest.isUserInputEnabled = !(state == ViewPager2.SCROLL_STATE_DRAGGING)
        }

        override fun onPageScrolled(
            position: Int,
            positionOffset: Float,
            positionOffsetPixels: Int
        ) {
            super.onPageScrolled(position, positionOffset, positionOffsetPixels)
        }

        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            binding.tlMyRequestTabs.getTabAt(position)?.select()

        }
    }

    private fun initViewPager() {

        try {
            binding.vpMyRequest.isSaveFromParentEnabled = false
            binding.vpMyRequest.isSaveEnabled = false

        }catch (e:Exception){}
        val viewPagerAdapter = ViewPagerAdapter(childFragmentManager,lifecycle)

        binding.vpMyRequest.adapter = viewPagerAdapter

        try {
            binding.vpMyRequest.registerOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }

        TabLayoutMediator(binding.tlMyRequestTabs,binding.vpMyRequest,object : TabLayoutMediator.TabConfigurationStrategy{
            override fun onConfigureTab(tab: TabLayout.Tab, position: Int) {
            }
        })


        binding.tlMyRequestTabs.removeAllTabs()
        if(binding.tlMyRequestTabs.tabCount < 4){
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("New"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Accepted"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Completed"))
            binding.tlMyRequestTabs.addTab(binding.tlMyRequestTabs.newTab().setText("Canceled"))

        }

        binding.tlMyRequestTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.position?.let {
                    binding.vpMyRequest.currentItem = it
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

    }



    class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {

        override fun getItemCount(): Int {
            return 4
        }


        override fun createFragment(position: Int): Fragment {
            return when(position){
                0 -> {BookingNewFragment()}
                1 -> {BookingAcceptedFragment()}
                2 -> {BookingCompletedFragment()}
                3 -> {BookingCanceledFragment()}
                else -> BookingNewFragment()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        when(loginAndSetProfileStatus(sharedPreferencesHelper)){
            200->initViewPager()
            300-> {
                (activity as HomeActivity).fromBookingFrag()
                startActivity(Intent(context, SetProfileActivity::class.java))
//                requireActivity().finish()
            }
            400-> {
                (activity as HomeActivity).fromBookingFrag()
                startActivity(Intent(context, LoginActivity::class.java))
//                requireActivity().finish()
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            binding.vpMyRequest.unregisterOnPageChangeCallback(onPageChangeCallback)
        }catch (e:Exception){

        }
    }


}