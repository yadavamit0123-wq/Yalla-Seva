package com.yallaseva.adapters

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yallaseva.R
import com.yallaseva.databinding.LayoutCustomImageViewerDialogBinding
import io.agora.chat.Conversation

class RvConversationsListAdapter(val context: Context, val arrListConversation: MutableList<Conversation>,
                                 val userClick: ChatUserClickListener
) : RecyclerView.Adapter<RvConversationsListAdapter.ViewHolder>(){

    interface ChatUserClickListener{
        fun onUserClick(arrPersonDetail: ArrayList<String>)
    }

lateinit var mParent: ViewGroup
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val ivProfilePic : ImageView = itemView.findViewById(R.id.ivProfilePic)
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBio: TextView = itemView.findViewById(R.id.tvBio)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val llChatItem: LinearLayout = itemView.findViewById(R.id.llChatItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        mParent=parent
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_rv_chat_list, parent, false))
    }

    override fun getItemCount(): Int {
        return arrListConversation.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val arrPersonDetail=ArrayList<String>()
        arrListConversation[position].apply {

//            arrPersonDetail.add(userImg)
//            arrPersonDetail.add(first_name+" "+last_name)
//            arrPersonDetail.add(gender)
//            arrPersonDetail.add(bio)
//            arrPersonDetail.add(_id)

            holder.tvName.text = "User "+lastMessage.from
            holder.tvBio.text = ""+lastMessage.body
            Glide.with(context)
                .load("userImg")
                .placeholder(R.drawable.loading_gif)
                .error(R.drawable.img_gray_male)
                .into(holder.ivProfilePic)

            holder.llChatItem.setOnClickListener {
                userClick.onUserClick(arrPersonDetail)

            }

        }



    }

    private fun showProfilePicDialog(image:String,gender:String) {
        val builder = AlertDialog.Builder(context)
        //builder.setTitle("Alert!")

        R.layout.layout_custom_image_viewer_dialog
        val picViewerBinding= LayoutCustomImageViewerDialogBinding
            .inflate(LayoutInflater.from(context))
        builder.setView(picViewerBinding.root)

        picViewerBinding.ivImage.setImageResource(R.drawable.img_gray)

            Glide.with(context)
                .load(image)
                .placeholder(R.drawable.loading_gif)
                .error(if (gender == "female") R.drawable.img_gray_female else R.drawable.img_gray_male)
                .into(picViewerBinding.ivImage)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()


    }

    fun clearAll(){
        arrListConversation.clear()
        notifyDataSetChanged()
    }

    fun addAll(newData: ArrayList<Conversation>?) {
        newData?.let {
            arrListConversation.addAll(it)
            notifyDataSetChanged()
        }
    }


}