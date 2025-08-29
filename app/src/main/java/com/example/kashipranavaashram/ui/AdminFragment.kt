package com.example.kashipranavaashram.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.kashipranavaashram.databinding.FragmentAdminBinding
import androidx.recyclerview.widget.LinearLayoutManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.kashipranavaashram.data.repository.AshramRepository
import com.example.kashipranavaashram.data.network.LocalAshramApiService
import android.widget.Toast

class AdminFragment : Fragment() {
    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = BookingsAdapter(emptyList())

        binding.btnPrevDay.setOnClickListener { shiftDay(-1) }
        binding.btnNextDay.setOnClickListener { shiftDay(1) }
        
        // Load bookings for current date
        loadBookings(Date(binding.calendarAdmin.date))
    }

    private fun shiftDay(delta: Int) {
        val current = Date(binding.calendarAdmin.date)
        val next = Date(current.time + delta * 24L * 60 * 60 * 1000)
        binding.calendarAdmin.date = next.time
        loadBookings(next)
    }

    private fun loadBookings(date: Date) {
        val repository = AshramRepository(LocalAshramApiService(requireContext()))
        val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(date)
        
        viewLifecycleOwner.lifecycleScope.launch {
            repository.getBookingsForDate(dateStr)
                .collect { response ->
                    if (response.status && response.data != null) {
                        val bookings = response.data.map { booking ->
                            BookingItem(
                                name = booking.guestName ?: "No Name",
                                room = "Room ${booking.roomNumber} (${booking.roomType})"
                            )
                        }
                        (binding.rvBookings.adapter as? BookingsAdapter)?.submitList(bookings)
                    } else {
                        toast(response.message ?: "Error loading bookings")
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

data class BookingItem(val name: String, val room: String)

class BookingsAdapter(private var items: List<BookingItem>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<BookingViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<BookingItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class BookingViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
    fun bind(item: BookingItem) {
        val title = itemView.findViewById<android.widget.TextView>(android.R.id.text1)
        val subtitle = itemView.findViewById<android.widget.TextView>(android.R.id.text2)
        title.text = item.name
        subtitle.text = item.room
    }
}


