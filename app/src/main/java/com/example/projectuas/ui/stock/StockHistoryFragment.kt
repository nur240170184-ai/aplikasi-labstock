package com.example.projectuas.ui.stock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.databinding.FragmentStockHistoryBinding
import com.example.projectuas.ui.adapter.StockTransactionAdapter
import com.example.projectuas.ui.viewmodel.InventoryViewModel

class StockHistoryFragment : Fragment() {

    private var _binding: FragmentStockHistoryBinding? = null
    private val binding get() = _binding!!

    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private lateinit var adapter: StockTransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        inventoryViewModel.loadData()
    }

    private fun setupRecyclerView() {
        adapter = StockTransactionAdapter()
        binding.rvTransactions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTransactions.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            inventoryViewModel.loadData()
        }
    }

    private fun observeViewModel() {
        inventoryViewModel.transactionList.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
            if (transactions.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvTransactions.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvTransactions.visibility = View.VISIBLE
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
