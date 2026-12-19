package com.cscorner.ecormersapp.ui.auth


import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.cscorner.ecormersapp.R
import com.cscorner.ecormersapp.data.viewmodel.AuthUiState
import com.cscorner.ecormersapp.data.viewmodel.AuthViewModel
import com.cscorner.ecormersapp.databinding.FragmentRegisterBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRegisterBinding.bind(view)

        setupRoleDropdown()
        setupClickListeners()
        observeAuthState()
    }

    // Role dropdown
    private fun setupRoleDropdown() {

        val roles = listOf("Customer", "Seller")

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            roles
        )

        binding.etRole.setAdapter(adapter)

        binding.etRole.setOnClickListener {
            binding.etRole.showDropDown()
        }
    }

    // Button click listeners
    private fun setupClickListeners() {

        binding.btnRegister.setOnClickListener {

            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val role = binding.etRole.text.toString().trim()
            val password = binding.etPassword.text.toString()

            // Empty validation
            if (
                name.isEmpty() ||
                email.isEmpty() ||
                role.isEmpty() ||
                password.isEmpty()
            ) {
                showToast("Please fill all fields")
                return@setOnClickListener
            }

            // Email validation
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showToast("Please enter a valid email")
                return@setOnClickListener
            }

            // Role validation
            if (role != "Customer" && role != "Seller") {
                showToast("Please select a valid role")
                return@setOnClickListener
            }

            // Password validation
            if (password.length < 6) {
                showToast("Password must be at least 6 characters")
                return@setOnClickListener
            }

            // Call ViewModel
            viewModel.register(
                name = name,
                email = email,
                password = password,
                role = role
            )
        }

        // Navigate to Login
        binding.tvLogin.setOnClickListener {

            findNavController().navigate(
                R.id.action_register_to_login
            )
        }
    }

    // Observe StateFlow
    private fun observeAuthState() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                viewModel.authState.collect { state ->

                    when (state) {

                        is AuthUiState.Idle -> {
                            binding.btnRegister.isEnabled = true
                            binding.btnRegister.text = "CREATE ACCOUNT"
                        }

                        is AuthUiState.Loading -> {
                            binding.btnRegister.isEnabled = false
                            binding.btnRegister.text = "PLEASE WAIT..."
                        }

                        is AuthUiState.Success -> {

                            binding.btnRegister.isEnabled = true

                            showToast("Registration successful!")


                            findNavController().navigate(
                                R.id.actions_register_to_home
                            )
                        }

                        is AuthUiState.Error -> {

                            binding.btnRegister.isEnabled = true
                            binding.btnRegister.text = "CREATE ACCOUNT"

                            showToast(state.message)
                        }

                        is AuthUiState.LoggedOut -> {
                            binding.btnRegister.isEnabled = true
                            binding.btnRegister.text = "CREATE ACCOUNT"
                        }
                    }
                }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
