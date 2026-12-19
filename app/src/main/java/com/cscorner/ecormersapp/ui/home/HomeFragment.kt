package com.cscorner.ecormersapp.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.cscorner.ecormersapp.R
import com.cscorner.ecormersapp.data.viewmodel.AuthUiState
import com.cscorner.ecormersapp.data.viewmodel.AuthViewModel
import com.cscorner.ecormersapp.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val ViewModel: AuthViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHomeBinding.bind(view)

        binding.rvProducts.layoutManager =
            GridLayoutManager(requireContext(), 2)

        // ProductAdapter and Firestore data will be connected
        // in the product listing phase.

        binding.ivProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        binding.logout.setOnClickListener {

            ViewModel.logout();

        }
        observeAuthState()
    }

    fun observeAuthState(){
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ){
                ViewModel.authState.collect { state ->

                    when(state){
                        is AuthUiState.LoggedOut -> {
                            findNavController().navigate(
                                R.id.home_to_login
                            )
                        }

                        is AuthUiState.Error -> {
                            Toast.makeText(
                                requireContext(),
                                state.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        else -> Unit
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