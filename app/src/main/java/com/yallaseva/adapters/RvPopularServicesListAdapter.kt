package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails

class RvPopularServicesListAdapter (val context: Context, val arrListProvider: MutableList<ProviderDetails>
) : RecyclerView.Adapter<RvPopularServicesListAdapter.ViewHolder>(){


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvViewDetails: TextView = itemView.findViewById(R.id.tvViewDetails)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_popular_services_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListProvider.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListProvider[position].apply {

            holder.tvCategory.text = first_name+" "+last_name
//            holder.ivCategory.setImageResource(serviceImage)
            Glide.with(context)
                .load(userImg)
                .placeholder(R.drawable.loading_gif) // Placeholder image while loading
                .error(R.drawable.img_gray) // Image to display if the load fails
                .into(holder.ivCategory)
        }

        holder.tvViewDetails.background


    }
    fun addAll(newData: ArrayList<ProviderDetails>?) {
        newData?.let {
            arrListProvider.addAll(it)
            notifyDataSetChanged()
        }
    }

    fun clearAll() {
        arrListProvider.clear()
        notifyDataSetChanged()
    }

}