package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.LayoutRvServiceProviderListBinding
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.utils.LocationHelper

class RvServiceProvidersAdapter(
    val context: Context, val arrListProvider: MutableList<ProviderDetails>,
    val providerClick: ProviderClickListener
) : RecyclerView.Adapter<RvServiceProvidersAdapter.ViewHolder>(){


    interface ProviderClickListener{
        fun onOfferBidClick(providerDetails: ProviderDetails, min_price: Int)
        fun onProviderClick(providerDetails: ProviderDetails, min_price: Int)

        fun onProfilePicClick(ivPic:ImageView, imageUrl:String,gender:String)
    }
    class ViewHolder(val binding: LayoutRvServiceProviderListBinding) : RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        val binding = LayoutRvServiceProviderListBinding.inflate(inflater, parent, false)
        R.layout.layout_rv_service_provider_list
//        val lp = binding.root.layoutParams
//        lp.width = parent.measuredWidth / 4
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return arrListProvider.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListProvider[position].apply {
            with(holder.binding) {
                val locationHelper = LocationHelper(context)
                val location = coordinates
                val address = locationHelper.getAddressFromLocation(location[0], location[1])

                tvServiceProviderName.text = "" + first_name + " " + last_name
//            ivCategory.setImageResource(serviceImage)
                Glide.with(context)
                    .load(userImg)
                    .placeholder(R.drawable.loading_gif) // Placeholder image while loading
                    .error(R.drawable.img_gray) // Image to display if the load fails
                    .into(ivServiceProviderPic)

                tvStartingCost.text = min_price.toString()
                tvExperience.text =
                    if(Experience > 1) "$Experience Years" else "$Experience Year"

                tvAddress.text = address

                tvReviewCount.text = review_count
                rbReviewRating.rating = avg_rating.toFloat()

                tvOfferBidBtn.setOnClickListener {
                    providerClick.onOfferBidClick(arrListProvider[position], min_price)
                }
                llProviderItem.setOnClickListener {
                    providerClick.onProviderClick(arrListProvider[position], min_price)
                }
                ivServiceProviderPic.setOnClickListener {
                    providerClick.onProfilePicClick(ivServiceProviderPic, userImg, gender)
                }
            }


        }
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