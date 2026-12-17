package com.yallaseva.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.provider_details.res.Category

class RvCategoriesSpecificListAdapter (val context: Context, val arrListCategory: MutableList<Category>)
    : RecyclerView.Adapter<RvCategoriesSpecificListAdapter.ViewHolder>(){


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_categories_specific_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListCategory.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        arrListCategory[position].apply {

            holder.tvCategory.apply {
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.TRANSPARENT)
                text = name
            }
//            holder.ivCategory.setImageResource(serviceImage)
            Glide.with(context)
                .load(categoryImg)
                .thumbnail(Glide.with(context).load(R.drawable.loading_gif)) // Placeholder image while loading
                .error(R.drawable.img_gray) // Image to display if the load fails
                .into(holder.ivCategory)
        }



    }



    fun addAll(newData: ArrayList<Category>?) {
        newData?.let {
            arrListCategory.addAll(it)
            notifyDataSetChanged()
        }
    }
    fun clearAll() {
        arrListCategory.clear()
        notifyDataSetChanged()
    }

}