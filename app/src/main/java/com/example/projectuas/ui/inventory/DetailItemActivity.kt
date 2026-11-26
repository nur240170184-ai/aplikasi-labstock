package com.example.projectuas.ui.inventory

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.projectuas.R
import com.example.projectuas.data.model.Barang
import com.example.projectuas.databinding.ActivityDetailItemBinding
import com.example.projectuas.ui.stock.StockInActivity
import com.example.projectuas.ui.stock.StockOutActivity
import com.example.projectuas.ui.viewmodel.InventoryViewModel

class DetailItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailItemBinding
    private val inventoryViewModel: InventoryViewModel by viewModels()
    private var currentBarang: Barang? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        currentBarang = intent.getSerializableExtra("BARANG_DATA") as? Barang

        displayDetails()
        setupListeners()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        inventoryViewModel.loadData()
    }

    private fun displayDetails() {
        val b = currentBarang ?: return
        binding.tvDetailId.text = b.id
        binding.tvDetailName.text = b.name
        binding.tvDetailCategory.text = b.category.ifEmpty { "Umum" }
        binding.tvDetailStock.text = "${b.stock} Unit"
        binding.tvDetailLocation.text = b.location.ifEmpty { "-" }
        binding.tvDetailDate.text = b.dateAdded.ifEmpty { "-" }
        binding.tvDetailNotes.text = b.notes.ifEmpty { "-" }

        when (b.condition) {
            "Baik" -> {
                binding.tvDetailCondition.text = "Baik"
                binding.tvDetailCondition.setBackgroundResource(R.drawable.bg_badge_good)
                binding.tvDetailCondition.setTextColor(ContextCompat.getColor(this, R.color.status_good_text))
            }
            "Rusak Ringan" -> {
                binding.tvDetailCondition.text = "Rusak Ringan"
                binding.tvDetailCondition.setBackgroundResource(R.drawable.bg_badge_warning)
                binding.tvDetailCondition.setTextColor(ContextCompat.getColor(this, R.color.status_warning_text))
            }
            else -> {
                binding.tvDetailCondition.text = "Rusak Berat"
                binding.tvDetailCondition.setBackgroundResource(R.drawable.bg_badge_danger)
                binding.tvDetailCondition.setTextColor(ContextCompat.getColor(this, R.color.status_danger_text))
            }
        }

        if (b.imageUrl.isNotEmpty()) {
            binding.ivDetailPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(this)
                .load(b.imageUrl)
                .placeholder(R.drawable.ic_placeholder_item)
                .error(R.drawable.ic_placeholder_item)
                .into(binding.ivDetailPhoto)
        } else {
            binding.ivDetailPhoto.scaleType = ImageView.ScaleType.CENTER_INSIDE
            binding.ivDetailPhoto.setImageResource(R.drawable.ic_placeholder_item)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddEditItemActivity::class.java)
            intent.putExtra("BARANG_DATA", currentBarang)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        binding.btnQuickStockIn.setOnClickListener {
            val intent = Intent(this, StockInActivity::class.java)
            intent.putExtra("PRESELECT_BARANG_ID", currentBarang?.id)
            startActivity(intent)
        }

        binding.btnQuickStockOut.setOnClickListener {
            val intent = Intent(this, StockOutActivity::class.java)
            intent.putExtra("PRESELECT_BARANG_ID", currentBarang?.id)
            startActivity(intent)
        }
    }

    private fun showDeleteConfirmation() {
        val b = currentBarang ?: return
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_confirm_title))
            .setMessage(getString(R.string.delete_confirm_msg, b.name))
            .setPositiveButton(getString(R.string.btn_confirm)) { _, _ ->
                inventoryViewModel.deleteBarang(b.id)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun observeViewModel() {
        inventoryViewModel.barangList.observe(this) { list ->
            val updated = list.find { it.id == currentBarang?.id }
            if (updated != null) {
                currentBarang = updated
                displayDetails()
            }
        }

        inventoryViewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        inventoryViewModel.message.observe(this) { msg ->
            if (!msg.isNullOrBlank()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        inventoryViewModel.operationSuccess.observe(this) { success ->
            if (success == true) {
                finish()
            }
        }
    }
}
