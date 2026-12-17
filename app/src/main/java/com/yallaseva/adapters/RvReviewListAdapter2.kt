package com.yallaseva.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.models_api.listing.provider_details.res.ProviderReview
import java.text.SimpleDateFormat
import java.util.Locale

class RvReviewListAdapter2 (val context: Context, val arrListReview: MutableList<ProviderReview>
) : RecyclerView.Adapter<RvReviewListAdapter2.ViewHolder>(){


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvReviewerName: TextView = itemView.findViewById(R.id.tvReviewerName)
        val ivReviewerPic: ImageView = itemView.findViewById(R.id.ivReviewerPic)
        val tvReviewMsg: TextView = itemView.findViewById(R.id.tvReviewMsg)
        val tvReviewDate: TextView = itemView.findViewById(R.id.tvReviewDate)
        val rbReviewRating: RatingBar = itemView.findViewById(R.id.rbReviewRating)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_review_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListReview.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        arrListReview[position].apply {

            holder.tvReviewerName.text=first_name+" "+last_name
            Glide.with(context)
                .load(userImg)
                .placeholder(R.drawable.loading_gif)
//                .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .error(R.drawable.img_gray_male)
                .into(holder.ivReviewerPic)

            holder.tvReviewDate.text = formatDate(createdAt)
            holder.tvReviewMsg.text = review
            holder.rbReviewRating.rating=rating.toFloat()

        }

    }


    private fun formatDate(dateString: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        // Parse the input date string
        val date = inputFormat.parse(dateString)

        // Format the parsed date to desired format
        return outputFormat.format(date)
    }
    fun addAll(newData: ArrayList<ProviderReview>?) {
        newData?.let {
            arrListReview.addAll(it)
            notifyDataSetChanged()
        }
    }


}