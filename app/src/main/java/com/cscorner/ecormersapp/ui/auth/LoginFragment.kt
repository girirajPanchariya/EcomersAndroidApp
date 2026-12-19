
package com.cscorner.ecormersapp.ui.auth

import android.os.Bundle
import android.view.View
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
import com.cscorner.ecormersapp.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentLoginBinding.bind(view)

        setupClickListeners()
        observeAuthState()
    }

    private fun setupClickListeners() {

        // LOGIN BUTTON
        binding.btnLogin.setOnClickListener {

            val email = binding.etEmail.text
                .toString()
                .trim()

            val password = binding.etPassword.text
                .toString()

            if (email.isEmpty()) {
                binding.etEmail.error = "Enter email"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.etPassword.error = "Enter password"
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        // REGISTER BUTTON
        binding.tvRegister.setOnClickListener {

            findNavController().navigate(
                R.id.action_login_to_register
            )
        }

        // FORGOT PASSWORD
        binding.tvForgotPassword.setOnClickListener {

            Toast.makeText(
                requireContext(),
                "Forgot password feature coming soon",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeAuthState() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                viewModel.authState.collect { state ->

                    when (state) {

                        is AuthUiState.Idle -> {
                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "LOGIN"
                        }

                        is AuthUiState.Loading -> {

                            binding.btnLogin.isEnabled = false
                            binding.btnLogin.text = "Please wait..."
                        }

                        is AuthUiState.Success -> {

                            binding.btnLogin.isEnabled = true

                            Toast.makeText(
                                requireContext(),
                                "Welcome ${state.profile.name}",
                                Toast.LENGTH_SHORT
                            ).show()

                            viewModel.resetState()

                            findNavController().navigate(
                                R.id.action_login_to_home
                            )
                        }

                        is AuthUiState.Error -> {

                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "LOGIN"

                            Toast.makeText(
                                requireContext(),
                                state.message,
                                Toast.LENGTH_LONG
                            ).show()

                            viewModel.resetState()
                        }

                        is AuthUiState.LoggedOut -> {
                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "LOGIN"
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
