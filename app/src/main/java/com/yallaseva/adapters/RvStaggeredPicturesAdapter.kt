package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.provider_details.res.Picture

class RvStaggeredPicturesAdapter(val context: Context, val arrListPicture: MutableList<Picture>
) : RecyclerView.Adapter<RvStaggeredPicturesAdapter.ViewHolder>(){


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivImage: ImageView = itemView.findViewById(R.id.ivImage)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_staggered_image, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListPicture.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListPicture[position].apply {

            Glide.with(context)
                .load(image)
                .placeholder(R.drawable.loading_gif)
                .error(R.drawable.img_gray)
                .into(holder.ivImage)
        }

    }


    fun addAll(newData: ArrayList<Picture>?) {
        newData?.let {
            arrListPicture.addAll(it)
            notifyDataSetChanged()
        }
    }


}