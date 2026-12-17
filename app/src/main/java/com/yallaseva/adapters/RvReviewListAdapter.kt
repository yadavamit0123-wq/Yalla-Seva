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
import com.yallaseva.models_api.listing.all_reviews.res.ReviewDetail

class RvReviewListAdapter (val context: Context, val arrListReview: MutableList<ReviewDetail>
) : RecyclerView.Adapter<RvReviewListAdapter.ViewHolder>(){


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

            holder.tvReviewerName.text=fname+" "+lname
            Glide.with(context)
                .load(userImg)
                .placeholder(R.drawable.loading_gif)
//                .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .error(R.drawable.img_gray_male)
                .into(holder.ivReviewerPic)

            holder.tvReviewDate.text = createdAt
            holder.tvReviewMsg.text = review
            holder.rbReviewRating.rating=rating.toFloat()

        }

    }


    fun addAll(newData: ArrayList<ReviewDetail>?) {
        newData?.let {
            arrListReview.addAll(it)
            notifyDataSetChanged()
        }
    }


}