package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails
import com.yallaseva.utils.SharedPreferencesHelper

class RvProvidersPhonebookAdapter(
    val context: Context,
    val arrListProvider: MutableList<ProviderDetails>, val providerClick:ProviderClick
) : RecyclerView.Adapter<RvProvidersPhonebookAdapter.ViewHolder>() {

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    companion object {
        private const val REQUEST_CALL_PHONE_PERMISSION = 1
    }
    interface ProviderClick{
        fun onProviderListBtnClick(
            providerId: String,
            providerPhone: String,
            arrPersonDetail: ArrayList<String>,
            from: Int
        )

        fun onProviderClick(providerDetails: ProviderDetails, min_price: Int)
        fun onProfilePicClick(ivPic:ImageView, imageUrl:String,gender:String)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProviderPic: ImageView = itemView.findViewById(R.id.ivProviderPic)
        val llVoiceCall: LinearLayout = itemView.findViewById(R.id.llVoiceCall)
        val llWifiCall: LinearLayout = itemView.findViewById(R.id.llWifiCall)
        val llChat: LinearLayout = itemView.findViewById(R.id.llChat)
        val llWhatsApp: LinearLayout = itemView.findViewById(R.id.llWhatsApp)
        val tvPersonName: TextView = itemView.findViewById(R.id.tvPersonName)
        val tvPersonPhone: TextView = itemView.findViewById(R.id.tvPersonPhone)
        val llItem: LinearLayout = itemView.findViewById(R.id.llItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_providers_phonebook_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListProvider.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(context)
        val userId=sharedPreferencesHelper.getString("KeyUserId","")

        val arrPersonDetail=ArrayList<String>()
        arrListProvider[position].apply {
            arrPersonDetail.add(userImg)
            arrPersonDetail.add("$first_name $last_name")
            arrPersonDetail.add(gender)
            arrPersonDetail.add("Hey! I'm available")
            arrPersonDetail.add(_id)
            arrPersonDetail.add(userId)

            holder.tvPersonName.text = "$first_name $last_name"
            holder.tvPersonPhone.text = "+"+countryCode+""+mobile+""
            Glide.with(context)
                .load(userImg)
                .placeholder(R.drawable.loading_gif) // Placeholder image while loading
                .error(R.drawable.img_gray) // Image to display if the load fails
                .into(holder.ivProviderPic)


            holder.ivProviderPic.apply {
                setOnClickListener {
                    providerClick.onProfilePicClick(this,userImg,gender)
                }
            }
            holder.llVoiceCall.setOnClickListener {
                providerClick.onProviderListBtnClick(_id,mobile,arrPersonDetail,0)
            }
            holder.llWifiCall.setOnClickListener {
                providerClick.onProviderListBtnClick(_id, mobile, arrPersonDetail, 1)
            }
            holder.llChat.setOnClickListener {
                providerClick.onProviderListBtnClick(_id, mobile, arrPersonDetail, 2)
            }
            holder.llWhatsApp.setOnClickListener {
                providerClick.onProviderListBtnClick(_id, mobile, arrPersonDetail, 3)
            }
            holder.llItem.setOnClickListener {
                providerClick.onProviderClick(arrListProvider[position], min_price)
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
