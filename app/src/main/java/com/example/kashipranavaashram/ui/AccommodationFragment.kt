package com.example.kashipranavaashram.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.TextView
import android.app.DatePickerDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kashipranavaashram.R
import com.example.kashipranavaashram.databinding.FragmentAccommodationBinding
import com.example.kashipranavaashram.data.db.entities.Accommodation
import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.data.repository.AshramRepository
import com.example.kashipranavaashram.data.network.LocalAshramApiService
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class AccommodationFragment : Fragment() {
    private var _binding: FragmentAccommodationBinding? = null
    private val binding get() = _binding!!
    private lateinit var roomsAdapter: RoomsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccommodationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val categories = listOf("Regular Rooms", "9 Months Stay")
        binding.spCategory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        
        // Clear room list and rules when category changes
        binding.spCategory.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                roomsAdapter.submitList(emptyList())
                binding.tvRules.text = ""
                // Reset date selections
                binding.btnCheckin.text = "Check-in"
                binding.btnCheckout.text = "Checkout"
                // Reset number of people
                binding.etNumPeople.text?.clear()
                
                // Show placeholder text based on category
                val category = binding.spCategory.selectedItem?.toString()
                binding.tvRules.text = when(category) {
                    "Regular Rooms" -> "Select dates at least one month ahead from today and click Check Availability"
                    "9 Months Stay" -> "Select dates for exactly 9 months stay within next 3 months and click Check Availability"
                    else -> ""
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                roomsAdapter.submitList(emptyList())
                binding.tvRules.text = ""
                binding.btnCheckin.text = "Check-in"
                binding.btnCheckout.text = "Checkout"
                binding.etNumPeople.text?.clear()
            }
        })

        binding.btnCheckin.setOnClickListener { pickDate({ binding.btnCheckin.text = it }, true) }
        binding.btnCheckout.setOnClickListener { pickDate({ binding.btnCheckout.text = it }, false) }
        
        roomsAdapter = RoomsAdapter { room -> showBookingDialog(room) }
        binding.rvRooms.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRooms.adapter = roomsAdapter

        binding.btnCheckAvailability.setOnClickListener { validateAndCheck() }
    }

    private fun showBookingDialog(room: Accommodation) {
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(R.layout.dialog_room_booking)
            .create()

        dialog.show()

        val checkIn = binding.btnCheckin.text.toString()
        val checkOut = binding.btnCheckout.text.toString()
        val stayDuration = if (room.roomType == "Regular") {
            val days = ((parseDate(checkOut)?.time ?: 0) - (parseDate(checkIn)?.time ?: 0)) / (1000 * 60 * 60 * 24)
            "$days days"
        } else "9 months"

        val totalAmount = if (room.roomType == "Regular") {
            val days = ((parseDate(checkOut)?.time ?: 0) - (parseDate(checkIn)?.time ?: 0)) / (1000 * 60 * 60 * 24)
            room.pricePerDay * days
        } else room.totalPrice

        val advanceAmount = if (room.roomType == "Regular") {
            totalAmount // 100% for regular rooms
        } else {
            room.pricePerDay * 60 // 2 months rent for 9 months stay
        }

        dialog.findViewById<TextView>(R.id.tv_room_details)?.text = 
            "Room ${room.roomNumber}\nType: ${room.roomType}\nCapacity: ${room.noOfPeople} people\n" +
            "Duration: $stayDuration"

        dialog.findViewById<TextView>(R.id.tv_price_details)?.text = 
            "Price: ₹${room.pricePerDay}/day\nTotal Amount: ₹$totalAmount\n" +
            "Advance Required: ₹$advanceAmount"

        dialog.findViewById<TextView>(R.id.tv_payment_info)?.text = if (room.roomType == "Regular") {
            "* Full payment required for booking\n* No refund on cancellation"
        } else {
            "* Two months rent (₹$advanceAmount) required as advance\n" +
            "* Advance will be returned after the stay period\n" +
            "* No refund on early cancellation"
        }

        dialog.findViewById<MaterialButton>(R.id.btn_cancel)?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<MaterialButton>(R.id.btn_book)?.setOnClickListener {
            val name = dialog.findViewById<EditText>(R.id.et_guest_name)?.text?.toString()
            val age = dialog.findViewById<EditText>(R.id.et_guest_age)?.text?.toString()?.toIntOrNull()
            val phone = dialog.findViewById<EditText>(R.id.et_guest_phone)?.text?.toString()
            val address = dialog.findViewById<EditText>(R.id.et_guest_address)?.text?.toString()

            if (name.isNullOrBlank() || age == null || phone.isNullOrBlank() || address.isNullOrBlank()) {
                toast("Please fill all details")
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val repository = AshramRepository(LocalAshramApiService(requireContext()))
                
                val updatedRoom = room.copy(
                    bookingStatus = "BOOKED",
                    guestName = name,
                    guestAge = age,
                    guestPhone = phone,
                    guestAddress = address,
                    totalPrice = totalAmount,
                    advancePaid = advanceAmount,
                    bookedBy = "SELF", // You can modify this based on your login system
                    checkInDate = checkIn,
                    checkOutDate = checkOut
                )
                
                // Convert to API model
                val apiRoom = AccommodationResponse(
                    id = updatedRoom.id,
                    roomNumber = updatedRoom.roomNumber,
                    roomType = updatedRoom.roomType,
                    checkInDate = updatedRoom.checkInDate,
                    checkOutDate = updatedRoom.checkOutDate,
                    noOfPeople = updatedRoom.noOfPeople,
                    pricePerDay = updatedRoom.pricePerDay,
                    totalPrice = updatedRoom.totalPrice,
                    advancePaid = updatedRoom.advancePaid,
                    bookingStatus = updatedRoom.bookingStatus,
                    createdDate = updatedRoom.createdDate,
                    bookedBy = updatedRoom.bookedBy,
                    guestName = updatedRoom.guestName,
                    guestAge = updatedRoom.guestAge,
                    guestAddress = updatedRoom.guestAddress,
                    guestPhone = updatedRoom.guestPhone
                )
                
                repository.updateRoom(apiRoom).collect { response ->
                    withContext(Dispatchers.Main) {
                        if (response.status) {
                            dialog.dismiss()
                            toast("Room booked successfully!")
                            validateAndCheck() // Refresh the room list
                        } else {
                            toast(response.message ?: "Error booking room")
                        }
                    }
                }
            }
        }
    }

    private fun pickDate(onPicked: (String) -> Unit, isCheckIn: Boolean = true) {
        val today = Calendar.getInstance()
        val category = binding.spCategory.selectedItem?.toString() ?: ""
        
        // For check-in date
        val minDate = today.clone() as Calendar
        
        // For check-out date, use check-in date if available
        val checkInDate = if (!isCheckIn && !binding.btnCheckin.text.equals("Check-in")) {
            parseDate(binding.btnCheckin.text.toString())?.let { date ->
                Calendar.getInstance().apply { time = date }
            }
        } else null
        
        val cal = Calendar.getInstance()
        
        // Set initial date based on context
        when {
            !isCheckIn && checkInDate != null -> {
                // For check-out, start from day after check-in
                cal.time = checkInDate.time
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            category == "9 Months Stay" -> {
                // For 9 months stay, suggest starting date 3 months from today
                cal.add(Calendar.MONTH, 3) // Start from 3 months ahead
                cal.set(Calendar.DAY_OF_MONTH, 1) // First day of month
            }
            else -> {
                // For regular rooms, start from tomorrow
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        val dialog = DatePickerDialog(requireContext(), { _, y, m, d ->
            onPicked("%02d-%02d-%04d".format(d, m + 1, y))
            
            // If this is check-in date being set, update check-out to maintain minimums
            if (isCheckIn) {
                val checkInCal = Calendar.getInstance()
                checkInCal.set(y, m, d)
                
                // Reset check-out date if it's now invalid
                val checkOutText = binding.btnCheckout.text.toString()
                if (!checkOutText.equals("Checkout")) {
                    val checkOutDate = parseDate(checkOutText)
                    if (checkOutDate?.before(checkInCal.time) == true) {
                        binding.btnCheckout.text = "Checkout"
                    }
                }
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))

        // Set minimum date
        when {
            !isCheckIn && checkInDate != null -> {
                // For check-out, minimum is day after check-in
                val minCheckOut = checkInDate.clone() as Calendar
                minCheckOut.add(Calendar.DAY_OF_MONTH, 1)
                dialog.datePicker.minDate = minCheckOut.timeInMillis
            }
            else -> {
                // For others, minimum is today
                dialog.datePicker.minDate = minDate.timeInMillis
            }
        }

        // Set minimum and maximum dates based on category
        when (category) {
            "Regular Rooms" -> {
                // For Regular Rooms: Can only book after 1 month from today
                val minRegularDate = Calendar.getInstance()
                minRegularDate.add(Calendar.MONTH, 1)
                minRegularDate.add(Calendar.DAY_OF_MONTH, 1)  // Start from day after 1 month
                dialog.datePicker.minDate = minRegularDate.timeInMillis
                
                // Set a reasonable maximum (e.g., 6 months ahead)
                val maxDate = Calendar.getInstance()
                maxDate.add(Calendar.MONTH, 6)
                dialog.datePicker.maxDate = maxDate.timeInMillis
            }
            "9 Months Stay" -> {
                // For 9 Months Stay: Must book at least 3 months in advance
                val minDate = Calendar.getInstance()
                minDate.add(Calendar.MONTH, 3)
                dialog.datePicker.minDate = minDate.timeInMillis
                
                // Set a reasonable maximum (e.g., 6 months ahead)
                val maxDate = Calendar.getInstance()
                maxDate.add(Calendar.MONTH, 6)
                dialog.datePicker.maxDate = maxDate.timeInMillis
                
                // If this is checkout date, set minimum to 9 months after check-in
                if (!isCheckIn && checkInDate != null) {
                    checkInDate.add(Calendar.MONTH, 9)
                    dialog.datePicker.minDate = checkInDate.timeInMillis
                    dialog.datePicker.maxDate = checkInDate.timeInMillis  // Force exactly 9 months
                }
            }
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validateAndCheck() {
        val category = binding.spCategory.selectedItem?.toString() ?: ""
        val checkIn = binding.btnCheckin.text.toString()
        val checkOut = binding.btnCheckout.text.toString()
        val people = binding.etNumPeople.text?.toString()?.toIntOrNull() ?: 0

        if (category.isBlank() || checkIn.equals("Check-in", true) || checkOut.equals("Checkout", true)) {
            toast("Please select category, check-in and checkout dates")
            return
        }
        if (people <= 0) {
            toast("Enter number of people")
            return
        }

        val (inDate, outDate) = parseDate(checkIn) to parseDate(checkOut)
        if (inDate == null || outDate == null || !outDate.after(inDate)) {
            toast("Checkout must be after Check-in")
            return
        }

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        if (inDate.before(today.time)) {
            toast("Check-in date cannot be in the past")
            return
        }

        val diffDaysFromToday = ((inDate.time - today.timeInMillis) / (24L * 60 * 60 * 1000)).toInt()

        if (category == "Regular Rooms") {
            if (diffDaysFromToday <= 31) {
                toast("Regular rooms can only be booked for dates after one month from today")
                return
            }
            binding.tvRules.text = "Rule summary:\n- Bookings only allowed for dates after one month from today\n- 100% payment due now\n- No refund on cancellation\n- No show on day 1 cancels booking"
            loadAvailableRooms("Regular", people, inDate, outDate)
        } else {
            // 9 Months Stay
            val months = monthDiff(inDate, outDate)
            if (months != 9) {
                toast("9 months stay must be exactly 9 months")
                return
            }
            if (diffDaysFromToday <= 92) {  // Changed from > to <=
                toast("9 months stay can only be booked for dates starting at least three months from today")
                return
            }
            binding.tvRules.text = "Rule summary:\n- Bookings only allowed for dates starting 3 months from today\n- Must be exactly 9 months duration\n- Pay 2 months rent as advance now\n- Advance returned post-stay after dues\n- No refund on cancellation\n- No show on first day cancels booking"
            loadAvailableRooms("9Months", people, inDate, outDate)
        }
    }

    private fun parseDate(text: String): java.util.Date? {
        return try {
            java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.US).parse(text)
        } catch (e: Exception) { null }
    }

    private fun monthDiff(start: java.util.Date, end: java.util.Date): Int {
        val c1 = Calendar.getInstance().apply { time = start }
        val c2 = Calendar.getInstance().apply { time = end }
        val years = c2.get(Calendar.YEAR) - c1.get(Calendar.YEAR)
        val months = c2.get(Calendar.MONTH) - c1.get(Calendar.MONTH)
        val days = c2.get(Calendar.DAY_OF_MONTH) - c1.get(Calendar.DAY_OF_MONTH)
        var total = years * 12 + months
        if (days < 0) total -= 1
        return total
    }

    private fun toast(msg: String) {
        android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun loadAvailableRooms(type: String, requiredPeople: Int, checkIn: java.util.Date, checkOut: java.util.Date?) {
        val repository = AshramRepository(LocalAshramApiService(requireContext()))
        
        viewLifecycleOwner.lifecycleScope.launch {
            val checkInStr = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.US).format(checkIn)
            val checkOutStr = checkOut?.let { 
                java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.US).format(it) 
            } ?: ""

            repository.getAvailableRooms(checkInStr, checkOutStr, type, requiredPeople)
                .collect { response ->
                    if (response.status && response.data != null) {
                        withContext(Dispatchers.Main) {
                            roomsAdapter.submitList(response.data.map { apiRoom ->
                                // Convert API response to DB entity (temporary until full API migration)
                                Accommodation(
                                    id = apiRoom.id,
                                    roomNumber = apiRoom.roomNumber,
                                    roomType = apiRoom.roomType,
                                    checkInDate = apiRoom.checkInDate,
                                    checkOutDate = apiRoom.checkOutDate,
                                    noOfPeople = apiRoom.noOfPeople,
                                    pricePerDay = apiRoom.pricePerDay,
                                    totalPrice = apiRoom.totalPrice,
                                    advancePaid = apiRoom.advancePaid,
                                    bookingStatus = apiRoom.bookingStatus,
                                    createdDate = apiRoom.createdDate,
                                    bookedBy = apiRoom.bookedBy,
                                    guestName = apiRoom.guestName,
                                    guestAge = apiRoom.guestAge,
                                    guestAddress = apiRoom.guestAddress,
                                    guestPhone = apiRoom.guestPhone
                                )
                            })
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            toast(response.message ?: "Error loading rooms")
                        }
                    }
                }
        }
    }
}

class RoomsAdapter(private val onRoomSelected: (Accommodation) -> Unit) : 
    RecyclerView.Adapter<RoomsAdapter.RoomViewHolder>() {
    
    private var rooms = listOf<Accommodation>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(com.example.kashipranavaashram.R.layout.item_room, parent, false)
        return RoomViewHolder(view, onRoomSelected)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(rooms[position])
    }

    override fun getItemCount() = rooms.size

    fun submitList(newRooms: List<Accommodation>) {
        rooms = newRooms
        notifyDataSetChanged()
    }

    class RoomViewHolder(
        view: View, 
        private val onRoomSelected: (Accommodation) -> Unit
    ) : RecyclerView.ViewHolder(view) {
        private val typeText = view.findViewById<TextView>(com.example.kashipranavaashram.R.id.tv_room_type)
        private val capacityText = view.findViewById<TextView>(com.example.kashipranavaashram.R.id.tv_capacity)
        private val datesText = view.findViewById<TextView>(com.example.kashipranavaashram.R.id.tv_dates)
        private val statusText = view.findViewById<TextView>(com.example.kashipranavaashram.R.id.tv_status)
        private val priceText = view.findViewById<TextView>(com.example.kashipranavaashram.R.id.tv_price)
        private lateinit var currentRoom: Accommodation

        init {
            view.setOnClickListener { onRoomSelected(currentRoom) }
        }

        fun bind(room: Accommodation) {
            currentRoom = room
            typeText.text = "Room ${room.roomNumber} (${room.roomType})"
            capacityText.text = "Capacity: ${room.noOfPeople} people"
            datesText.text = "Available from: ${room.checkInDate}" + 
                           (if (room.checkOutDate != null) " to ${room.checkOutDate}" else "")
            statusText.text = room.bookingStatus
            
            val price = if (room.roomType == "Regular") {
                "₹${room.pricePerDay}/day"
            } else {
                "₹${room.totalPrice} for 9 months"
            }
            priceText.text = price
        }
    }
}


