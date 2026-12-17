package com.yallaseva.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.yallaseva.databinding.FragmentTutorialSecondBinding
import com.yallaseva.ui.activities.about_app.TutorialActivity

class TutorialSecondFragment : Fragment() {
    lateinit var binding:FragmentTutorialSecondBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentTutorialSecondBinding.inflate(layoutInflater)

        val tutorialActivity=(activity as TutorialActivity)


        return binding.root
    }
}