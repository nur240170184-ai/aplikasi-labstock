package com.example.projectuas.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.data.model.Barang
import com.example.projectuas.databinding.ItemBarangBinding

class BarangAdapter(
    private val onItemClick: (Barang) -> Unit
) : ListAdapter<Barang, BarangAdapter.BarangViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemBarangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BarangViewHolder(private val binding: ItemBarangBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Barang) {
            val context = binding.root.context
            binding.tvItemName.text = item.name
            binding.tvItemCategory.text = item.category.ifEmpty { "Umum" }
            binding.tvItemLocation.text = item.location.ifEmpty { "-" }
            binding.tvStockCount.text = item.stock.toString()

            // Condition badge styling
            when (item.condition) {
                "Baik" -> {
                    binding.tvItemCondition.text = "Baik"
                    binding.tvItemCondition.setBackgroundResource(R.drawable.bg_badge_good)
                    binding.tvItemCondition.setTextColor(ContextCompat.getColor(context, R.color.status_good_text))
                }
                "Rusak Ringan" -> {
                    binding.tvItemCondition.text = "Rusak Ringan"
                    binding.tvItemCondition.setBackgroundResource(R.drawable.bg_badge_warning)
                    binding.tvItemCondition.setTextColor(ContextCompat.getColor(context, R.color.status_warning_text))
                }
                else -> {
                    binding.tvItemCondition.text = "Rusak Berat"
                    binding.tvItemCondition.setBackgroundResource(R.drawable.bg_badge_danger)
                    binding.tvItemCondition.setTextColor(ContextCompat.getColor(context, R.color.status_danger_text))
                }
            }

            // Image loading
            if (item.imageUrl.isNotEmpty()) {
                Glide.with(context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_placeholder_item)
                    .error(R.drawable.ic_placeholder_item)
                    .into(binding.ivItemPhoto)
            } else {
                binding.ivItemPhoto.setImageResource(R.drawable.ic_placeholder_item)
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Barang>() {
        override fun areItemsTheSame(oldItem: Barang, newItem: Barang): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Barang, newItem: Barang): Boolean {
            return oldItem == newItem
        }
    }
}
