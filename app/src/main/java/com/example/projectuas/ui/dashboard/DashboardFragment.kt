package com.example.projectuas.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.R
import com.example.projectuas.data.repository.LabRepository
import com.example.projectuas.databinding.FragmentDashboardBinding
import com.example.projectuas.ui.adapter.BarangAdapter
import com.example.projectuas.ui.inventory.AddEditItemActivity
import com.example.projectuas.ui.inventory.DetailItemActivity
import com.example.projectuas.ui.stock.StockInActivity
import com.example.projectuas.ui.stock.StockOutActivity
import com.example.projectuas.ui.viewmodel.InventoryViewModel
import com.example.projectuas.util.ThemeManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private lateinit var adapter: BarangAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUserHeader()
        setupRecyclerView()
        setupQuickActions()
        observeViewModel()

        inventoryViewModel.loadData()
    }

    private fun setupUserHeader() {
        val repo = LabRepository(requireContext())
        val user = repo.getCurrentUserSession()
        val name = user?.name ?: "Pengelola Lab"
        binding.tvWelcomeName.text = "Halo, $name"

        updateThemeIcon()
        binding.btnThemeToggle.setOnClickListener {
            ThemeManager.toggleLightDark(requireContext())
        }
    }

    private fun updateThemeIcon() {
        val isDark = ThemeManager.isDarkModeActive(requireContext())
        binding.btnThemeToggle.setImageResource(
            if (isDark) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
        )
    }

    private fun setupRecyclerView() {
        adapter = BarangAdapter { barang ->
            val intent = Intent(requireContext(), DetailItemActivity::class.java)
            intent.putExtra("BARANG_DATA", barang)
            startActivity(intent)
        }
        binding.rvRecentItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentItems.adapter = adapter
    }

    private fun setupQuickActions() {
        binding.btnQuickAdd.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditItemActivity::class.java))
        }
        binding.btnQuickStockIn.setOnClickListener {
            startActivity(Intent(requireContext(), StockInActivity::class.java))
        }
        binding.btnQuickStockOut.setOnClickListener {
            startActivity(Intent(requireContext(), StockOutActivity::class.java))
        }
        binding.btnSeedData.setOnClickListener {
            inventoryViewModel.seedSampleData()
        }
        binding.cardLowStockAlert.setOnClickListener {
            navigateToInventory()
        }
        binding.btnViewLowStock.setOnClickListener {
            navigateToInventory()
        }
        binding.swipeRefresh.setOnRefreshListener {
            inventoryViewModel.loadData()
        }
    }

    private fun navigateToInventory() {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.menu_inventory
    }

    private fun observeViewModel() {
        inventoryViewModel.dashboardMetrics.observe(viewLifecycleOwner) { metrics ->
            binding.tvStatTotalItems.text = metrics.totalItems.toString()
            binding.tvStatCategories.text = metrics.totalCategories.toString()
            binding.tvStatGoodCondition.text = metrics.goodConditionCount.toString()
            binding.tvStatLowStock.text = metrics.lowStockCount.toString()

            if (metrics.lowStockCount > 0) {
                binding.cardLowStockAlert.visibility = View.VISIBLE
                binding.tvLowStockDesc.text = "Ada ${metrics.lowStockCount} barang dengan stok tersisa ≤ 5 unit."
            } else {
                binding.cardLowStockAlert.visibility = View.GONE
            }
        }

        inventoryViewModel.barangList.observe(viewLifecycleOwner) { items ->
            val recent = items.take(5)
            adapter.submitList(recent)
            if (recent.isEmpty()) {
                binding.tvEmptyRecent.visibility = View.VISIBLE
                binding.rvRecentItems.visibility = View.GONE
            } else {
                binding.tvEmptyRecent.visibility = View.GONE
                binding.rvRecentItems.visibility = View.VISIBLE
            }
        }

        inventoryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        inventoryViewModel.message.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) {
                android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
