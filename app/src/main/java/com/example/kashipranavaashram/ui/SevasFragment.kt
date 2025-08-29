package com.example.kashipranavaashram.ui

import android.os.Bundle
import com.example.kashipranavaashram.R
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kashipranavaashram.databinding.FragmentSevasBinding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.kashipranavaashram.data.db.entities.Seva
import com.example.kashipranavaashram.data.repository.AshramRepository
import com.example.kashipranavaashram.data.network.LocalAshramApiService
import android.widget.Toast

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SevasFragment : Fragment() {
    private var _binding: FragmentSevasBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSevasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvSevas.layoutManager = LinearLayoutManager(requireContext())
        val adapter = SevasAdapter(emptyList())
        binding.rvSevas.adapter = adapter

        val repository = AshramRepository(LocalAshramApiService(requireContext()))
        
        viewLifecycleOwner.lifecycleScope.launch {
            repository.getAllSevas()
                .collect { response ->
                    if (response.status && response.data != null) {
                        // Convert API models to DB entities (temporary until full migration)
                        val sevas = response.data.map { apiSeva ->
                            Seva(
                                id = apiSeva.id,
                                sevaType = apiSeva.sevaType,
                                date = "",  // Will be set when booking
                                noOfPeople = 0,  // Will be set when booking
                                donationAmount = 0.0,  // Will be set when booking
                                bookingStatus = apiSeva.bookingStatus
                            )
                        }
                        adapter.submit(sevas)
                    } else {
                        toast(response.message ?: "Error loading sevas")
                    }
                }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class SevasAdapter(private var items: List<Seva>) :
    RecyclerView.Adapter<SevasViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SevasViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return SevasViewHolder(view)
    }

    override fun onBindViewHolder(holder: SevasViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<Seva>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class SevasViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(item: Seva) {
        val tv = itemView.findViewById<TextView>(android.R.id.text1)
        tv.text = item.sevaType
    }
}


