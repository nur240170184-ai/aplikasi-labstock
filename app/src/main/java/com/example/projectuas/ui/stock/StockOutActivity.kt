package com.example.projectuas.ui.stock

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.projectuas.data.model.Barang
import com.example.projectuas.data.model.StockTransaction
import com.example.projectuas.databinding.ActivityStockOutBinding
import com.example.projectuas.ui.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StockOutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockOutBinding
    private val inventoryViewModel: InventoryViewModel by viewModels()

    private var barangList: List<Barang> = emptyList()
    private var selectedBarang: Barang? = null
    private var preselectId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockOutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preselectId = intent.getStringExtra("PRESELECT_BARANG_ID")

        setupListeners()
        observeViewModel()

        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etDate.setText(todayStr)

        inventoryViewModel.loadData()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val selCal = Calendar.getInstance()
                selCal.set(year, month, day)
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.etDate.setText(sdf.format(selCal.time))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnSubmit.setOnClickListener {
            submitTransaction()
        }
    }

    private fun submitTransaction() {
        val b = selectedBarang
        if (b == null) {
            Toast.makeText(this, "Silakan pilih barang terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val qtyStr = binding.etQuantity.text.toString().trim()
        val qty = qtyStr.toIntOrNull() ?: 0
        if (qty <= 0) {
            binding.tilQuantity.error = "Jumlah harus lebih besar dari 0"
            return
        }

        if (b.stock < qty) {
            binding.tilQuantity.error = "Stok barang tidak mencukupi! Stok tersedia: ${b.stock}"
            Toast.makeText(this, "Stok barang tidak mencukupi!", Toast.LENGTH_LONG).show()
            return
        }

        val date = binding.etDate.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        val transaction = StockTransaction(
            barangId = b.id,
            barangName = b.name,
            type = "KELUAR",
            quantity = qty,
            date = date,
            notes = notes
        )

        inventoryViewModel.processStockTransaction(transaction)
    }

    private fun observeViewModel() {
        inventoryViewModel.barangList.observe(this) { list ->
            barangList = list
            val names = list.map { "${it.name} (${it.id}) - Stok Tersedia: ${it.stock}" }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spBarang.adapter = adapter

            if (list.isNotEmpty()) {
                val preselectIndex = list.indexOfFirst { it.id == preselectId }
                val initIndex = if (preselectIndex >= 0) preselectIndex else 0
                binding.spBarang.setSelection(initIndex)
                selectedBarang = list[initIndex]
                binding.tvCurrentStock.text = "Stok Tersedia: ${selectedBarang?.stock ?: 0}"
            }

            binding.spBarang.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (position in list.indices) {
                        selectedBarang = list[position]
                        binding.tvCurrentStock.text = "Stok Tersedia: ${selectedBarang?.stock ?: 0}"
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }

        inventoryViewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSubmit.isEnabled = !isLoading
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
