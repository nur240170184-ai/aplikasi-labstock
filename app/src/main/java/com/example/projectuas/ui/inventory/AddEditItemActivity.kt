package com.example.projectuas.ui.inventory

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.projectuas.data.model.Barang
import com.example.projectuas.databinding.ActivityAddEditItemBinding
import com.example.projectuas.ui.viewmodel.InventoryViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddEditItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditItemBinding
    private val inventoryViewModel: InventoryViewModel by viewModels()

    private var selectedImageUri: Uri? = null
    private var cameraTempUri: Uri? = null
    private var existingBarang: Barang? = null

    private val categories = arrayOf(
        "Komputer & Laptop",
        "Keyboard & Mouse",
        "Kabel & Proyektor",
        "Peralatan Praktikum",
        "Komponen Elektronik",
        "Lainnya"
    )

    private val conditions = arrayOf(
        "Baik",
        "Rusak Ringan",
        "Rusak Berat"
    )

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val savedUri = copyImageToAppStorage(it)
            selectedImageUri = savedUri
            binding.ivItemPreview.setImageURI(savedUri)
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && cameraTempUri != null) {
            selectedImageUri = cameraTempUri
            binding.ivItemPreview.setImageURI(cameraTempUri)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted: Boolean ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Izin kamera ditolak. Menggunakan gambar standar.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        existingBarang = intent.getSerializableExtra("BARANG_DATA") as? Barang

        setupSpinners()
        setupListeners()
        populateFormIfEditing()
        observeViewModel()
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = catAdapter

        val condAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, conditions)
        condAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCondition.adapter = condAdapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.btnCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSave.setOnClickListener {
            saveItem()
        }
    }

    private fun launchCamera() {
        try {
            val photoFile = File.createTempFile("IMG_${System.currentTimeMillis()}_", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES))
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", photoFile)
            cameraTempUri = uri
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            Toast.makeText(this, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyImageToAppStorage(sourceUri: Uri): Uri {
        return try {
            val file = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ITEM_${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file)
        } catch (_: Exception) {
            sourceUri
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        val dpd = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance()
            selectedDate.set(year, month, dayOfMonth)
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.etDate.setText(sdf.format(selectedDate.time))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        dpd.show()
    }

    private fun populateFormIfEditing() {
        val b = existingBarang
        if (b != null) {
            binding.tvFormTitle.text = "Form Edit Barang"
            binding.etId.setText(b.id)
            binding.etId.isEnabled = false
            binding.etName.setText(b.name)
            binding.etStock.setText(b.stock.toString())
            binding.etLocation.setText(b.location)
            binding.etDate.setText(b.dateAdded)
            binding.etNotes.setText(b.notes)

            val catPos = categories.indexOf(b.category)
            if (catPos >= 0) binding.spCategory.setSelection(catPos)

            val condPos = conditions.indexOf(b.condition)
            if (condPos >= 0) binding.spCondition.setSelection(condPos)

            if (b.imageUrl.isNotEmpty()) {
                Glide.with(this).load(b.imageUrl).into(binding.ivItemPreview)
            }
        } else {
            binding.tvFormTitle.text = "Form Tambah Barang"
            val autoId = "BRG-${System.currentTimeMillis().toString().takeLast(6)}"
            binding.etId.setText(autoId)
            val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            binding.etDate.setText(todayStr)
        }
    }

    private fun saveItem() {
        val id = binding.etId.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val category = binding.spCategory.selectedItem?.toString() ?: "Lainnya"
        val stockStr = binding.etStock.text.toString().trim()
        val condition = binding.spCondition.selectedItem?.toString() ?: "Baik"
        val location = binding.etLocation.text.toString().trim()
        val dateAdded = binding.etDate.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (name.isBlank()) {
            binding.tilName.error = "Nama barang wajib diisi"
            return
        }
        val stock = stockStr.toIntOrNull() ?: 0

        val imgUrl = selectedImageUri?.toString() ?: existingBarang?.imageUrl ?: ""

        val barang = Barang(
            id = id,
            name = name,
            category = category,
            stock = stock,
            condition = condition,
            location = location,
            dateAdded = dateAdded,
            notes = notes,
            imageUrl = imgUrl
        )

        inventoryViewModel.saveBarang(barang)
    }

    private fun observeViewModel() {
        inventoryViewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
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
