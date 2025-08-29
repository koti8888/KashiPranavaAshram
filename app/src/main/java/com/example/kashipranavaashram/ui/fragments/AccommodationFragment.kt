package com.example.kashipranavaashram.ui.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.kashipranavaashram.business.BookingManager
import com.example.kashipranavaashram.data.network.models.AccommodationResponse
import com.example.kashipranavaashram.databinding.FragmentAccommodationBinding
import com.example.kashipranavaashram.ui.viewmodels.AccommodationViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AccommodationFragment : Fragment() {
    private var _binding: FragmentAccommodationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AccommodationViewModel by viewModels()
    private var selectedRoom: AccommodationResponse? = null
    private lateinit var bookingManager: BookingManager
    
    private val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.US)
    private var checkInDate: Date? = null
    private var checkOutDate: Date? = null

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
        bookingManager = BookingManager(viewModel.repository)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.apply {
            // Set up date pickers
            checkInDatePicker.setOnClickListener { showDatePicker(true) }
            checkOutDatePicker.setOnClickListener { showDatePicker(false) }

            // Set up booking button
            bookButton.setOnClickListener { validateAndBook() }

            // Set up room type selection
            roomTypeGroup.setOnCheckedChangeListener { _, checkedId ->
                when (checkedId) {
                    R.id.regularRoomButton -> setupRegularRoomUI()
                    R.id.nineMonthsButton -> setupNineMonthsUI()
                }
            }
        }
    }

    private fun showDatePicker(isCheckIn: Boolean) {
        val calendar = Calendar.getInstance()
        val minDate = Calendar.getInstance()
        
        // Set minimum dates based on room type
        when {
            binding.regularRoomButton.isChecked -> {
                minDate.add(Calendar.MONTH, 1)
            }
            binding.nineMonthsButton.isChecked -> {
                minDate.add(Calendar.MONTH, 3)
            }
        }

        // If check-out date picker and check-in is selected, set minimum to check-in date
        if (!isCheckIn && checkInDate != null) {
            minDate.time = checkInDate!!
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                val date = calendar.time
                val formattedDate = dateFormat.format(date)

                if (isCheckIn) {
                    checkInDate = date
                    binding.checkInDateText.text = formattedDate
                    // Reset check-out date if it's before new check-in date
                    if (checkOutDate != null && checkOutDate!!.before(date)) {
                        checkOutDate = null
                        binding.checkOutDateText.text = ""
                    }
                } else {
                    checkOutDate = date
                    binding.checkOutDateText.text = formattedDate
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = minDate.timeInMillis
            show()
        }
    }

    private fun setupRegularRoomUI() {
        binding.apply {
            // Reset dates
            checkInDate = null
            checkOutDate = null
            checkInDateText.text = ""
            checkOutDateText.text = ""
            
            // Update UI elements for regular room booking
            durationInfo.text = "Regular rooms can be booked for any duration"
            advanceInfo.text = "100% advance payment required"
        }
    }

    private fun setupNineMonthsUI() {
        binding.apply {
            // Reset dates
            checkInDate = null
            checkOutDate = null
            checkInDateText.text = ""
            checkOutDateText.text = ""
            
            // Update UI elements for 9-months booking
            durationInfo.text = "This is a 9-month stay package"
            advanceInfo.text = "2 months rent as advance payment"
        }
    }

    private fun validateAndBook() {
        val name = binding.guestNameInput.text.toString()
        val age = binding.guestAgeInput.text.toString().toIntOrNull()
        val phone = binding.guestPhoneInput.text.toString()
        val address = binding.guestAddressInput.text.toString()

        // Validate guest details
        when (val validation = bookingManager.validateBookingDetails(name, age, phone, address)) {
            is BookingManager.BookingValidation.Invalid -> {
                showError(validation.message)
                return
            }
            else -> {}
        }

        // Validate dates
        if (checkInDate == null || checkOutDate == null) {
            showError("Please select both check-in and check-out dates")
            return
        }

        val roomType = if (binding.regularRoomButton.isChecked) "Regular" else "9Months"
        when (val validation = bookingManager.validateBookingDates(checkInDate!!, checkOutDate!!, roomType)) {
            is BookingManager.BookingValidation.Invalid -> {
                showError(validation.message)
                return
            }
            else -> {}
        }

        // All validations passed, proceed with booking
        selectedRoom?.let { room ->
            lifecycleScope.launch {
                binding.progressBar.visibility = View.VISIBLE
                bookingManager.processBooking(
                    room = room,
                    checkIn = dateFormat.format(checkInDate!!),
                    checkOut = dateFormat.format(checkOutDate!!),
                    guestName = name,
                    guestAge = age!!,
                    guestPhone = phone,
                    guestAddress = address
                ).collect { response ->
                    binding.progressBar.visibility = View.GONE
                    if (response.status) {
                        showBookingConfirmation()
                    } else {
                        showError(response.message ?: "Booking failed")
                    }
                }
            }
        } ?: showError("Please select a room first")
    }

    private fun showBookingConfirmation() {
        // Navigate to booking confirmation screen or show success dialog
        Snackbar.make(binding.root, "Booking confirmed successfully!", Snackbar.LENGTH_LONG).show()
        // You might want to navigate to a confirmation screen here
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private fun observeViewModel() {
        viewModel.rooms.observe(viewLifecycleOwner) { rooms ->
            // Update room selection UI
            // This would depend on your specific UI implementation
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
