package com.example.kashipranavaashram.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.kashipranavaashram.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.kashipranavaashram.R
import com.example.kashipranavaashram.ui.adapters.QuotesAdapter
import android.os.Handler
import android.os.Looper
import com.bumptech.glide.Glide
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.kashipranavaashram.data.repository.AshramRepository
import com.example.kashipranavaashram.data.network.LocalAshramApiService
import android.widget.Toast

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var quotesAdapter: QuotesAdapter
    private val quoteScrollHandler = Handler(Looper.getMainLooper())
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            _binding?.let { binding ->
                val nextItem = (binding.quotesPager.currentItem + 1) % quotesAdapter.itemCount
                binding.quotesPager.currentItem = nextItem
                quoteScrollHandler.postDelayed(this, 5000) // Scroll every 5 seconds
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupHeroSection()
        setupQuickActions()
        setupQuotes()
        setupNewsUpdates()
    }

    private fun setupHeroSection() {
        // The hero image is now set directly in the layout using android:src
    }

    private fun setupQuickActions() {
        val bottomNav = activity?.findViewById<BottomNavigationView>(R.id.bottom_navigation)
        
        binding.accommodationCard.setOnClickListener {
            bottomNav?.selectedItemId = R.id.nav_accommodation
        }
        binding.sevasCard.setOnClickListener {
            bottomNav?.selectedItemId = R.id.nav_sevas
        }
        binding.donationsCard.setOnClickListener {
            bottomNav?.selectedItemId = R.id.nav_donations
        }
    }

    private fun setupQuotes() {
        val repository = AshramRepository(LocalAshramApiService(requireContext()))
        
        viewLifecycleOwner.lifecycleScope.launch {
            repository.getQuotes()
                .collect { response ->
                    if (response.status && response.data != null) {
                        quotesAdapter = QuotesAdapter(response.data.map { it.text })
                        binding.quotesPager.adapter = quotesAdapter
                        binding.quotesPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL
                        startAutoScroll() // Restart auto-scroll after loading quotes
                    } else {
                        toast(response.message ?: "Error loading quotes")
                    }
                }
        }
    }

    private fun setupNewsUpdates() {
        binding.newsContent.text = """
            • Daily Abhishekam at 6:00 AM
            • Special monthly homam on Pournami
            • Free Annadanam every day
            • New meditation hall construction in progress
        """.trimIndent()
    }

    override fun onPause() {
        super.onPause()
        stopAutoScroll()
    }

    override fun onResume() {
        super.onResume()
        startAutoScroll()
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopAutoScroll()
        _binding = null
    }

    private fun startAutoScroll() {
        quoteScrollHandler.postDelayed(autoScrollRunnable, 5000)
    }

    private fun stopAutoScroll() {
        quoteScrollHandler.removeCallbacks(autoScrollRunnable)
    }
}


