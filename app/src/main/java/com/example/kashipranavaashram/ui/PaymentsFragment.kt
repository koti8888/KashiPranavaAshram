package com.example.kashipranavaashram.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.kashipranavaashram.databinding.FragmentPaymentsBinding
import android.widget.Toast

class PaymentsFragment : Fragment() {
    private var _binding: FragmentPaymentsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnSubmitPayment.setOnClickListener {
            val txnId = binding.etTxnId.text?.toString()?.trim().orEmpty()
            if (txnId.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter Transaction ID", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Payment captured: $txnId", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


