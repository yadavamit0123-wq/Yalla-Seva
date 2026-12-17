package com.yallaseva.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.yallaseva.R
import com.yallaseva.databinding.ItemWalletTransactionBinding
import com.yallaseva.models_api.wallet.WalletTxn

class WalletHistoryAdapter(private val items: List<WalletTxn>) :
    RecyclerView.Adapter<WalletHistoryAdapter.Holder>() {

    class Holder(val binding: ItemWalletTransactionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemWalletTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val credit = item.type == "credit"
        holder.binding.tvNote.text = item.note ?: item.source.orEmpty()
        holder.binding.tvDate.text = item.createdAt?.take(10).orEmpty()
        val amount = item.amount ?: 0.0
        holder.binding.tvAmount.text = if (credit) "+₹${amount.toInt()}" else "-₹${amount.toInt()}"
        holder.binding.tvAmount.setTextColor(
            ContextCompat.getColor(holder.itemView.context, if (credit) R.color.dark_green else R.color.black)
        )
    }
}
