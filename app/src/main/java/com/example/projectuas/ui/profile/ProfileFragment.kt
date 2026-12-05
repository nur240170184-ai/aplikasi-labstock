package com.example.projectuas.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.projectuas.R
import com.example.projectuas.data.repository.LabRepository
import com.example.projectuas.databinding.FragmentProfileBinding
import com.example.projectuas.ui.auth.LoginActivity
import com.example.projectuas.ui.viewmodel.AuthViewModel
import com.example.projectuas.util.ThemeManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        displayUserData()
        setupThemeControls()
        setupListeners()
    }

    private fun displayUserData() {
        val repo = LabRepository(requireContext())
        val user = repo.getCurrentUserSession()
        if (user != null) {
            binding.tvUserName.text = user.name.ifEmpty { "Pengelola Lab" }
            binding.tvUserEmail.text = user.email.ifEmpty { "email@labstock.com" }
        }
    }

    private fun setupThemeControls() {
        val ctx = requireContext()
        val isDark = ThemeManager.isDarkModeActive(ctx)
        binding.tvCurrentTheme.text = ThemeManager.getThemeLabel(ctx)
        binding.ivThemeIcon.setImageResource(
            if (isDark) R.drawable.ic_dark_mode else R.drawable.ic_light_mode
        )

        binding.switchDarkMode.setOnCheckedChangeListener(null)
        binding.switchDarkMode.isChecked = isDark
        binding.switchDarkMode.setOnCheckedChangeListener { _, checked ->
            val mode = if (checked) ThemeManager.MODE_DARK else ThemeManager.MODE_LIGHT
            ThemeManager.setThemeMode(ctx, mode)
        }

        binding.layoutThemeSelector.setOnClickListener {
            showThemeSelectionDialog()
        }
    }

    private fun showThemeSelectionDialog() {
        val ctx = requireContext()
        val options = arrayOf(
            getString(R.string.theme_mode_system),
            getString(R.string.theme_mode_light),
            getString(R.string.theme_mode_dark)
        )
        val currentMode = ThemeManager.getThemeMode(ctx)
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.theme_dialog_title))
            .setSingleChoiceItems(options, currentMode) { dialog, which ->
                ThemeManager.setThemeMode(ctx, which)
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya, Keluar") { _, _ ->
                    authViewModel.logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
