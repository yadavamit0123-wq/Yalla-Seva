package com.yallaseva.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import com.yallaseva.R
import com.yallaseva.databinding.FragmentBookServiceDateBinding
import com.yallaseva.ui.activities.BaseFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class BookServiceDateFragment : BaseFragment() {
    lateinit var binding: FragmentBookServiceDateBinding

    var currentYear=2000
    var selectedYear=2000

//    var selectedDay="01"
//    var selectedMonth="01"

    val  monthValues= arrayOf("January","February","March","April","May","June","July","August","September","October","November","December")
    lateinit var dateValues :ArrayList<String>
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentBookServiceDateBinding.inflate(layoutInflater)


        val calendar = Calendar.getInstance()
        currentYear= calendar.get(Calendar.YEAR).toString().toInt()
        selectedYear= calendar.get(Calendar.YEAR).toString().toInt()
        binding.tvYear.text="$selectedYear"

        dateValues=ArrayList()
        for (i in 1..31)
        {
            dateValues.add(String.format("%02d",i))
        }

        setMonthNumberPicker(binding.npMonth,monthValues)

        binding.npMonth.setOnValueChangedListener { numberPicker, previous, current ->
            Log.d("TAG141411", "month:$previous $current")
            val daysInMonth = when (current) {
                3, 5, 8, 10 -> 30 // April, June, September, November
                1 -> 28 // February (considering a non-leap year)
                else -> 31 // January, March, May, July, August, October, December
            }
            Log.d("TAG141411", "days in month:$daysInMonth")

            setDateNumberPicker(binding.npDate,dateValues,daysInMonth)
            //selectedMonth=String().format("%02d",current+1)

            val selectedMonth=binding.npMonth.value+1
            val selectedDay=binding.npDate.value+1
            val selDate="${String.format("%02d",selectedDay)}-${String.format("%02d",selectedMonth)}-$currentYear"
            if(isDatePassed(selDate)){
                selectedYear=currentYear+1
                binding.tvYear.text="$selectedYear"
            }
            else{
                selectedYear= currentYear
                binding.tvYear.text="$selectedYear"
            }
        }


        setDateNumberPicker(binding.npDate,dateValues,31)


        val currentMonth = calendar.get(Calendar.MONTH)
        binding.npMonth.value = currentMonth

        // Set the default date
        val currentDate = calendar.get(Calendar.DAY_OF_MONTH)
        binding.npDate.value = currentDate - 1 // Adjusting for 0-based index of NumberPicker


        binding.npDate.setOnValueChangedListener { _, _, newVal ->

            val selectedMonth=binding.npMonth.value+1
            val selectedDay=binding.npDate.value+1
            val selDate="${String.format("%02d",selectedDay)}-${String.format("%02d",selectedMonth)}-$currentYear"
            if(isDatePassed(selDate)){
                selectedYear=currentYear+1
                binding.tvYear.text="$selectedYear"
            }
            else{
                selectedYear= currentYear
                binding.tvYear.text="$selectedYear"
            }
        }

        binding.btnNext.setOnClickListener {
            val selectedMonth=binding.npMonth.value+1
            val selectedDay=binding.npDate.value+1

            Log.d("TAG78878", "${String.format("%02d",selectedDay)}-${String.format("%02d",selectedMonth)}-$selectedYear")

            val selectedDate="${String.format("%02d",selectedDay)}-${String.format("%02d",selectedMonth)}-$selectedYear"
            val bundle=Bundle().apply {
                putString("KeyCategoryId", arguments?.get("KeyCategoryId").toString())
                putString("KeyCategoryImg", arguments?.get("KeyCategoryImg").toString())
                putString("KeyCategoryName", arguments?.get("KeyCategoryName").toString())
                putString("KeyDate", ""+selectedDate)
            }
            val fragment = BookServiceTimeFragment()
            fragment.arguments = bundle
            val fragmentTransaction = requireActivity().supportFragmentManager.beginTransaction()
            fragmentTransaction.replace(R.id.flBookService, fragment,"TagBookServiceTimeFragment")
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.commit()
        }

        return binding.root
    }

    private fun setMonthNumberPicker(numberPicker: NumberPicker, numbers: Array<String>) {
        numberPicker.maxValue = numbers.size - 1
        numberPicker.minValue = 0
        numberPicker.wrapSelectorWheel = true
        numberPicker.displayedValues = numbers
    }

    private fun setDateNumberPicker(numberPicker: NumberPicker, numbers: ArrayList<String>,maxDate:Int) {
        numberPicker.maxValue = maxDate-1
        numberPicker.minValue = 0
        numberPicker.wrapSelectorWheel = true
        numberPicker.displayedValues = numbers.toTypedArray()
    }

    fun getSelectedDate():String{
        val selectedDay=String().format("%02d",""+binding.npDate.value)
        val selectedMonth=String().format("%02d",""+binding.npMonth.value)

        return "$selectedDay - $selectedMonth"
    }

    fun isDatePassed2(dateString: String): Boolean {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val currentDate = Calendar.getInstance().time
        val date = dateFormat.parse(dateString)
        return date != null && date.before(currentDate)
    }

    fun isDatePassed(dateString: String): Boolean {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance()
        yesterday.add(Calendar.DAY_OF_MONTH, -1)

        val date = dateFormat.parse(dateString)
        return date != null && date.before(yesterday.time)
    }

    fun isDatePassed3(dateString: String): Boolean {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val currentDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val date = dateFormat.parse(dateString)
        return date != null && date.before(currentDate.time)
    }

}

