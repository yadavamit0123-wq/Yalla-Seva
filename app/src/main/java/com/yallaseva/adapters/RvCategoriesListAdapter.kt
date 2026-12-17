package com.yallaseva.adapters

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.facebook.shimmer.ShimmerFrameLayout
import com.yallaseva.R
import com.yallaseva.databinding.LayoutChooseDestinationDialogBinding
import com.yallaseva.models_api.listing.all_category.res.CategoryDetails
import com.yallaseva.ui.activities.BookServiceActivity
import com.yallaseva.ui.activities.LoginActivity
import com.yallaseva.ui.activities.ProvidersPhoneBookActivity
import com.yallaseva.ui.activities.SetProfileActivity
import com.yallaseva.utils.SharedPreferencesHelper

class RvCategoriesListAdapter (val context: Context, val arrListCategory: MutableList<CategoryDetails>)
    : RecyclerView.Adapter<RvCategoriesListAdapter.ViewHolder>(){

    lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    companion object{
        var shimmerOn=true
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivCategory : ImageView = itemView.findViewById(R.id.ivCategory)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val clCategory: ConstraintLayout = itemView.findViewById(R.id.clCategory)
        val shimmerCategoryItem: ShimmerFrameLayout = itemView.findViewById(R.id.shimmerCategoryItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(context)

        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_categories_items, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListCategory.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        Log.d("TAG64647", "onBindViewHolder: $shimmerOn")
        if(!shimmerOn){
            holder.shimmerCategoryItem.hideShimmer()
            arrListCategory[position].apply {

                holder.tvCategory.apply {
                    setTextColor(Color.BLACK)
                    setBackgroundColor(Color.TRANSPARENT)
                    text = name
                }
//            holder.ivCategory.setImageResource(serviceImage)
                Glide.with(context)
                    .load(image)
                    .thumbnail(Glide.with(context).load(R.drawable.loading_gif)) // Placeholder image while loading
                    .error(R.drawable.img_gray) // Image to display if the load fails
                    .into(holder.ivCategory)
            }


            applyListeners(holder,position)
        }



    }

    private fun applyListeners(holder: ViewHolder, position: Int) {
        holder.clCategory.setOnClickListener {
            // Handle click on clCategory

            // Simulate hover effect for ivCategory
            holder.ivCategory.isHovered = true
            holder.ivCategory.isPressed = true
            holder.clCategory.isPressed = true

            // Delay to reset hover effect after a short duration
            it.postDelayed({
                holder.ivCategory.isHovered = false
                holder.ivCategory.isPressed = false
                holder.clCategory.isPressed = false
            }, 150)


            val isAlreadyLoggedIn=sharedPreferencesHelper.getString("KeyIsAlreadyLoggedIn","false")
            val isProfileSetupDone=sharedPreferencesHelper.getString("KeyIsProfileSetupDone","false")
            if(isAlreadyLoggedIn=="true" && isProfileSetupDone=="true"){
                showDestinationDialog(position)
            }
            else if(isAlreadyLoggedIn=="true" && isProfileSetupDone=="false"){
                val intent= Intent(context, SetProfileActivity::class.java)
                context.startActivity(intent)
            }
            else{
                val intent=Intent(context,LoginActivity::class.java)
                context.startActivity(intent)
            }

        }
        holder.clCategory.setOnLongClickListener {
            // Handle long click on clCategory

            // Simulate hover effect for ivCategory during long click
            holder.ivCategory.isHovered = true
            holder.ivCategory.isPressed = true
            holder.clCategory.isPressed = true

            // Delay to reset hover effect after a short duration
            it.postDelayed({
                holder.ivCategory.isHovered = false
                holder.ivCategory.isPressed = false
                holder.clCategory.isPressed = false
            }, 150)

            true // Consume the long click event
        }


        holder.clCategory.setOnHoverListener(object : View.OnHoverListener {
            override fun onHover(view: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_HOVER_ENTER,
                    MotionEvent.ACTION_HOVER_MOVE -> {
                        holder.ivCategory.isHovered = true
                        holder.ivCategory.isPressed = true
                        holder.clCategory.isPressed = true
                        return true
                    }
                    MotionEvent.ACTION_HOVER_EXIT -> {
                        holder.ivCategory.isHovered = false
                        holder.ivCategory.isPressed = false
                        holder.clCategory.isPressed = false
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun showDestinationDialog(position: Int) {
//        val options = arrayOf("Choose from Gallery", "Camera", "Cancel")

        val builder = AlertDialog.Builder(context)
        val inflater = LayoutInflater.from(context)
        R.layout.layout_choose_destination_dialog
        val docSourceBinding= LayoutChooseDestinationDialogBinding
            .inflate(inflater)
        builder.setView(docSourceBinding.root)

        val dialog = builder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        docSourceBinding.llBookAppointment.setOnClickListener {
            val intent= Intent(context, BookServiceActivity::class.java)
            intent.putExtra("KeyCategoryId",""+arrListCategory[position]._id)
            intent.putExtra("KeyCategoryImg",""+arrListCategory[position].image)
            intent.putExtra("KeyCategoryName",""+arrListCategory[position].name)
            context.startActivity(intent)
            dialog.dismiss()
        }
        docSourceBinding.llContactList.setOnClickListener {
            val intent= Intent(context, ProvidersPhoneBookActivity::class.java)
            intent.putExtra("KeyCategoryId",""+arrListCategory[position]._id)
            intent.putExtra("KeyCategoryImg",""+arrListCategory[position].image)
            intent.putExtra("KeyCategoryName",""+arrListCategory[position].name)
            context.startActivity(intent)
            dialog.dismiss()
        }


    }

    fun addAll(newData: MutableList<CategoryDetails>?) {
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