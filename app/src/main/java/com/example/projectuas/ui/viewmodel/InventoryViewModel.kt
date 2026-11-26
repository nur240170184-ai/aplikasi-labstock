package com.example.projectuas.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.projectuas.data.model.Barang
import com.example.projectuas.data.model.StockTransaction
import com.example.projectuas.data.repository.LabRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

data class DashboardMetrics(
    val totalItems: Int = 0,
    val totalCategories: Int = 0,
    val goodConditionCount: Int = 0,
    val lowStockCount: Int = 0
)

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LabRepository(application)

    private val _barangList = MutableLiveData<List<Barang>>(emptyList())
    val barangList: LiveData<List<Barang>> = _barangList

    private val _filteredBarangList = MutableLiveData<List<Barang>>(emptyList())
    val filteredBarangList: LiveData<List<Barang>> = _filteredBarangList

    private val _transactionList = MutableLiveData<List<StockTransaction>>(emptyList())
    val transactionList: LiveData<List<StockTransaction>> = _transactionList

    private val _dashboardMetrics = MutableLiveData<DashboardMetrics>()
    val dashboardMetrics: LiveData<DashboardMetrics> = _dashboardMetrics

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _operationSuccess = MutableLiveData<Boolean>()
    val operationSuccess: LiveData<Boolean> = _operationSuccess

    private var currentSearchQuery: String = ""
    private var currentCategoryFilter: String = "Semua Kategori"
    private var currentConditionFilter: String = "Semua Kondisi"

    fun loadData() {
        _loading.value = true
        viewModelScope.launch {
            val barangDeferred = async { repository.getAllBarang() }
            val transDeferred = async { repository.getAllTransactions() }
            val barangRes = barangDeferred.await()
            val transRes = transDeferred.await()
            _loading.value = false

            barangRes.onSuccess { items ->
                _barangList.value = items
                applyFilters()
                calculateMetrics(items)
            }
            transRes.onSuccess { trans ->
                _transactionList.value = trans
            }
        }
    }

    fun searchAndFilter(query: String? = null, category: String? = null, condition: String? = null) {
        if (query != null) currentSearchQuery = query.trim()
        if (category != null) currentCategoryFilter = category
        if (condition != null) currentConditionFilter = condition
        applyFilters()
    }

    private fun applyFilters() {
        val all = _barangList.value ?: emptyList()
        val filtered = all.filter { b ->
            val matchesQuery = currentSearchQuery.isEmpty() ||
                    b.name.contains(currentSearchQuery, ignoreCase = true) ||
                    b.id.contains(currentSearchQuery, ignoreCase = true)

            val matchesCategory = currentCategoryFilter == "Semua Kategori" ||
                    b.category.equals(currentCategoryFilter, ignoreCase = true)

            val matchesCondition = currentConditionFilter == "Semua Kondisi" ||
                    b.condition.equals(currentConditionFilter, ignoreCase = true)

            matchesQuery && matchesCategory && matchesCondition
        }
        _filteredBarangList.value = filtered
    }

    private fun calculateMetrics(items: List<Barang>) {
        val total = items.size
        val categories = items.map { it.category.trim() }.filter { it.isNotEmpty() }.distinct().size
        val goodCount = items.count { it.condition.equals("Baik", ignoreCase = true) }
        val lowStock = items.count { it.stock in 1..5 }
        _dashboardMetrics.value = DashboardMetrics(total, categories, goodCount, lowStock)
    }

    fun saveBarang(barang: Barang) {
        if (barang.name.isBlank()) {
            _message.value = "Nama barang tidak boleh kosong"
            return
        }
        if (barang.category.isBlank()) {
            _message.value = "Kategori barang wajib dipilih/diisi"
            return
        }
        if (barang.stock < 0) {
            _message.value = "Stok barang tidak boleh negatif"
            return
        }
        _loading.value = true
        viewModelScope.launch {
            val result = repository.saveBarang(barang)
            _loading.value = false
            result.onSuccess {
                _message.value = "Data barang berhasil disimpan"
                _operationSuccess.value = true
                loadData()
            }.onFailure { ex ->
                _message.value = ex.message ?: "Gagal menyimpan data barang"
            }
        }
    }

    fun deleteBarang(id: String) {
        _loading.value = true
        viewModelScope.launch {
            val result = repository.deleteBarang(id)
            _loading.value = false
            result.onSuccess {
                _message.value = "Barang berhasil dihapus"
                _operationSuccess.value = true
                loadData()
            }.onFailure { ex ->
                _message.value = ex.message ?: "Gagal menghapus barang"
            }
        }
    }

    fun processStockTransaction(transaction: StockTransaction) {
        if (transaction.quantity <= 0) {
            _message.value = "Jumlah transaksi harus lebih besar dari 0"
            return
        }

        val targetBarang = _barangList.value?.find { it.id == transaction.barangId }
        if (transaction.type == "KELUAR" && targetBarang != null && targetBarang.stock < transaction.quantity) {
            _message.value = "Stok barang tidak mencukupi! Stok saat ini: ${targetBarang.stock}"
            return
        }

        _loading.value = true
        viewModelScope.launch {
            val result = repository.saveTransaction(transaction)
            _loading.value = false
            result.onSuccess {
                _message.value = "Transaksi stok berhasil diproses"
                _operationSuccess.value = true
                loadData()
            }.onFailure { ex ->
                _message.value = ex.message ?: "Gagal memproses transaksi stok"
            }
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            _loading.value = true
            val sampleItems = listOf(
                Barang("BRG-101011", "Laptop ASUS ROG Strix", "Komputer & Laptop", 12, "Baik", "Lab Komputer A", "26/11/2026", "Unit PC praktik mahasiswa pemrograman", "", ""),
                Barang("BRG-202022", "Proyektor Epson EB-S41", "Kabel & Proyektor", 3, "Baik", "Ruang Multimedia", "26/11/2026", "Proyektor utama presentasi kelas", "", ""),
                Barang("BRG-303033", "Keyboard & Mouse Logitech MK220", "Keyboard & Mouse", 25, "Baik", "Rak Periferal 2", "26/11/2026", "Set keyboard mouse wireless", "", ""),
                Barang("BRG-404044", "Multimeter Digital Sanwa", "Peralatan Praktikum", 8, "Rusak Ringan", "Meja Praktikum Elektronika", "26/11/2026", "Perlu pengecekan baterai", "", ""),
                Barang("BRG-505055", "Kabel LAN UTP Cat6 10m", "Kabel & Proyektor", 15, "Baik", "Lemari Jaringan", "26/11/2026", "Kabel patch cord lab", "", "")
            )
            for (item in sampleItems) {
                repository.saveBarang(item)
            }
            _loading.value = false
            _message.value = "Data sampel laboratorium berhasil ditambahkan!"
            loadData()
        }
    }
}
