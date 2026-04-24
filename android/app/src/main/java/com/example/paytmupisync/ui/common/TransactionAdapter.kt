package com.example.paytmupisync.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.paytmupisync.data.model.TransactionDto
import com.example.paytmupisync.databinding.ItemTransactionBinding

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {
    private val items = mutableListOf<TransactionDto>()

    fun submitList(newItems: List<TransactionDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class TransactionViewHolder(
        private val binding: ItemTransactionBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TransactionDto) {
            binding.senderNameText.text = item.senderName
            binding.amountText.text = "Rs. %.2f".format(item.amount)
            binding.metaText.text = listOfNotNull(item.transactionId, item.receivedAt).joinToString(" • ")
        }
    }
}

