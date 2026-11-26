package com.example.projectuas.ui.inventory

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.databinding.FragmentInventoryBinding
import com.example.projectuas.ui.adapter.BarangAdapter
import com.example.projectuas.ui.viewmodel.InventoryViewModel

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private lateinit var adapter: BarangAdapter

    private val categories = arrayOf(
        "Semua Kategori",
        "Komputer & Laptop",
        "Keyboard & Mouse",
        "Kabel & Proyektor",
        "Peralatan Praktikum",
        "Komponen Elektronik",
        "Lainnya"
    )

    private val conditions = arrayOf(
        "Semua Kondisi",
        "Baik",
        "Rusak Ringan",
        "Rusak Berat"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinners()
        setupSearchInput()
        setupRecyclerView()
        setupFab()
        observeViewModel()

        inventoryViewModel.loadData()
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategoryFilter.adapter = catAdapter

        binding.spCategoryFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                inventoryViewModel.searchAndFilter(category = categories[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val condAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, conditions)
        condAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spConditionFilter.adapter = condAdapter

        binding.spConditionFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                inventoryViewModel.searchAndFilter(condition = conditions[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupSearchInput() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                inventoryViewModel.searchAndFilter(query = s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupRecyclerView() {
        adapter = BarangAdapter { barang ->
            val intent = Intent(requireContext(), DetailItemActivity::class.java)
            intent.putExtra("BARANG_DATA", barang)
            startActivity(intent)
        }
        binding.rvInventory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInventory.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            inventoryViewModel.loadData()
        }
    }

    private fun setupFab() {
        binding.fabAddItem.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditItemActivity::class.java))
        }
    }

    private fun observeViewModel() {
        inventoryViewModel.filteredBarangList.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            if (items.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvInventory.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvInventory.visibility = View.VISIBLE
            }
        }

        inventoryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
