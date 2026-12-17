package com.yallaseva.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.yallaseva.R

class CalendarDayMonthAdapter(
    val context: Context, val dates: MutableList<CalendarDate>,val onDateClick:DayMonthClickListener
) : RecyclerView.Adapter<CalendarDayMonthAdapter.ViewHolder>(){

    var highlightedPosition=0
    interface DayMonthClickListener{
        fun onDateSelected(date:String)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDay: TextView = itemView.findViewById(R.id.tvDay)
        val tvMonth: TextView = itemView.findViewById(R.id.tvMonth)
        val llDayMonth: LinearLayout = itemView.findViewById(R.id.llDayMonth)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_custom_day_month_picker, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val date = dates[position]
        holder.tvDay.text = date.day.toString()
        holder.tvMonth.text = date.month

        holder.apply {
            if(position==highlightedPosition){
                llDayMonth.setBackgroundResource(R.drawable.ripple_bg_day_month_highlight)
                tvDay.setTextColor(ContextCompat.getColor(context,R.color.astro_yellow))
                tvMonth.setTextColor(ContextCompat.getColor(context,R.color.astro_yellow))
            }
            else{
                llDayMonth.setBackgroundResource(R.drawable.ripple_bg_day_month_default)
                tvDay.setTextColor(ContextCompat.getColor(context,R.color.black))
                tvMonth.setTextColor(ContextCompat.getColor(context,R.color.black))
            }
        }

        holder.llDayMonth.setOnClickListener {
            Log.d("TAG63636", "onBindViewHolder: ${date.day} ${date.month} ${date.year}")
            onDateClick.onDateSelected("${date.day} ${date.month} ${date.year}")
        }

    }

    override fun getItemCount(): Int {
        return dates.size
    }

    fun addAll(newData: ArrayList<CalendarDate>?) {
        newData?.let {
            dates.addAll(it)
            notifyDataSetChanged()
        }
    }

    fun clearAll() {
        dates.clear()
        notifyDataSetChanged()
    }
    fun updateHighlightedPosition(getPosition:Int){
        highlightedPosition=getPosition
    }
}


data class CalendarDate(val day: Int, val month: String,val year:String)
