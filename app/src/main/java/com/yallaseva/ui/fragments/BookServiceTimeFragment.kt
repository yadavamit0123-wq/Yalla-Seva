package com.yallaseva.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.yallaseva.R
import com.yallaseva.databinding.FragmentBookServiceTimeBinding
import com.yallaseva.ui.activities.BaseFragment

class BookServiceTimeFragment : BaseFragment() {
    lateinit var binding: FragmentBookServiceTimeBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentBookServiceTimeBinding.inflate(layoutInflater)

//        val bookServiceActivity= activity as BookServiceActivity
//        bookServiceActivity.setCurrentPage(1)




        binding.btnNext.setOnClickListener {
            val hourOfDay = binding.idTimePicker.hour
            val minute = binding.idTimePicker.minute
            val isAm = hourOfDay < 12

            // Convert 24-hour format to 12-hour format
            val formattedHour = if (hourOfDay > 12) hourOfDay - 12 else hourOfDay
            val period = if (hourOfDay >= 12) "PM" else "AM"

            // Format minute with leading zero if needed
            val formattedMinute = if (minute < 10) "0$minute" else minute.toString()

            // Create the time string
            val selectedTime = String.format("%02d:%s %s", formattedHour, formattedMinute, period)

            // Now you can use the selectedTime variable as needed
            //Toast.makeText(requireContext(), "Selected Time: $selectedTime", Toast.LENGTH_SHORT).show()

            // You can also use individual components as needed
            val selectedHour = if (isAm && formattedHour == 0) 12 else formattedHour
//            Toast.makeText(requireContext(), "Selected Hour: $selectedHour", Toast.LENGTH_SHORT).show()
//            Toast.makeText(requireContext(), "Selected Minute: $formattedMinute", Toast.LENGTH_SHORT).show()
//            Toast.makeText(requireContext(), "AM/PM: ${if (isAm) "AM" else "PM"}", Toast.LENGTH_SHORT).show()



            val bundle=Bundle().apply {
                putString("KeyCategoryId", arguments?.get("KeyCategoryId").toString())
                putString("KeyCategoryImg", arguments?.get("KeyCategoryImg").toString())
                putString("KeyCategoryName", arguments?.get("KeyCategoryName").toString())
                putString("KeyDate", arguments?.get("KeyDate").toString())
                putString("KeyTime", ""+String.format("%02d:%s", formattedHour, formattedMinute))
                putString("KeyPeriod", ""+period)
            }

            val fragment = BookServiceLocationFragment()
            fragment.arguments = bundle
            val fragmentTransaction = requireActivity().supportFragmentManager.beginTransaction()
            fragmentTransaction.replace(R.id.flBookService, fragment,"TagBookServiceTimeFragment")
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.commit()
        }

        return binding.root
    }
}