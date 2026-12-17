package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.yallaseva.databinding.LayoutCustomDayMonthPickerBinding

class CustomCalendarDayMonthAdapter(
    private val context: Context,
    private val dates: MutableList<CalendarDateMonth>,
    private val onDateClick: DayMonthClickListener
) : RecyclerView.Adapter<CustomCalendarDayMonthAdapter.ViewHolder>() {

    interface DayMonthClickListener {
        fun onDateSelected(date: CalendarDateMonth)
    }

    class ViewHolder(val binding: LayoutCustomDayMonthPickerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        val binding = LayoutCustomDayMonthPickerBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val date = dates[position]
        with(holder.binding) {
            tvDay.text = date.day.toString()
            tvMonth.text = date.month

            llDayMonth.setOnClickListener {
                onDateClick.onDateSelected(date)
            }
        }
    }

    override fun getItemCount(): Int {
        return dates.size
    }

    fun addAll(newData: List<CalendarDateMonth>) {
        dates.addAll(newData)
        notifyDataSetChanged()
    }

    fun clearAll() {
        dates.clear()
        notifyDataSetChanged()
    }
}

data class CalendarDateMonth(val day: Int, val month: String, val year: String)
