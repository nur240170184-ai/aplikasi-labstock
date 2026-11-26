package com.example.projectuas.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.data.model.StockTransaction
import com.example.projectuas.databinding.ItemTransactionBinding

class StockTransactionAdapter :
    ListAdapter<StockTransaction, StockTransactionAdapter.TransactionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StockTransaction) {
            val context = binding.root.context
            binding.tvTransItemName.text = item.barangName
            binding.tvTransDate.text = item.date
            binding.tvTransNotes.text = item.notes.ifEmpty { "Tanpa catatan" }

            if (item.type == "MASUK") {
                binding.tvTransType.text = "BARANG MASUK"
                binding.tvTransType.setTextColor(ContextCompat.getColor(context, R.color.trans_in_text))
                binding.tvTransQty.text = "+${item.quantity}"
                binding.tvTransQty.setTextColor(ContextCompat.getColor(context, R.color.trans_in_text))
                binding.ivTransIcon.setImageResource(R.drawable.ic_stock_in)
                binding.ivTransIcon.setBackgroundResource(R.drawable.bg_trans_in)
                binding.ivTransIcon.setColorFilter(ContextCompat.getColor(context, R.color.trans_in_text))
            } else {
                binding.tvTransType.text = "BARANG KELUAR"
                binding.tvTransType.setTextColor(ContextCompat.getColor(context, R.color.trans_out_text))
                binding.tvTransQty.text = "-${item.quantity}"
                binding.tvTransQty.setTextColor(ContextCompat.getColor(context, R.color.trans_out_text))
                binding.ivTransIcon.setImageResource(R.drawable.ic_stock_out)
                binding.ivTransIcon.setBackgroundResource(R.drawable.bg_trans_out)
                binding.ivTransIcon.setColorFilter(ContextCompat.getColor(context, R.color.trans_out_text))
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<StockTransaction>() {
        override fun areItemsTheSame(oldItem: StockTransaction, newItem: StockTransaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: StockTransaction, newItem: StockTransaction): Boolean {
            return oldItem == newItem
        }
    }
}
