package com.yallaseva.adapters

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.all_providers.res.AllService
import com.yallaseva.models_api.listing.all_providers.res.ProviderDetails

class CategoriesSpecificListAdapter(
    val context: Context,
    val arrListCategory: MutableList<AllService>,
    val categoryClick: CategoryClickListener,
    val dialog: AlertDialog,
    val providerDetails: ProviderDetails, val from:String
)
    : RecyclerView.Adapter<CategoriesSpecificListAdapter.ViewHolder>(){

        interface CategoryClickListener{
            fun onCategoryItemClick(
                serviceId: String,
                serviceName: String,
                serviceImg: String,
                min_price: Int,
                providerDetails: ProviderDetails,
                from: String
            )
        }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvStartingCost: TextView = itemView.findViewById(R.id.tvStartingCost)
        val llCategory: LinearLayout = itemView.findViewById(R.id.llCategory)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_categories_dialog_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListCategory.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        arrListCategory[position].apply {

            holder.tvCategory.apply {
                setTextColor(Color.BLACK)
                setBackgroundColor(Color.TRANSPARENT)
                text = service_name
            }
            holder.tvStartingCost.text=""+min_price
//            holder.ivCategory.setImageResource(serviceImage)
            Glide.with(context)
                .load(image)
                .thumbnail(Glide.with(context).load(R.drawable.loading_gif)) // Placeholder image while loading
                .error(R.drawable.img_gray) // Image to display if the load fails
                .into(holder.ivCategory)

            holder.llCategory.setOnClickListener {
                categoryClick.onCategoryItemClick(service_id,service_name,image,min_price,providerDetails,from)
                Toast.makeText(context, "$service_name selected.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }



    }



    fun addAll(newData: ArrayList<AllService>?) {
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